package com.example.contactsroomapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.room.Room;

import java.util.List;
import java.util.concurrent.Executors;

public class ContactsListFragment extends Fragment {

    private AppDatabase appDatabase;
    private ContactAdapter adapter;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    readContactsAndSave();
                } else {
                    Toast.makeText(requireContext(), "Permission Denied", Toast.LENGTH_SHORT).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_contacts_list, container, false);

        androidx.recyclerview.widget.RecyclerView recyclerView = view.findViewById(R.id.recyclerViewContacts);
        View btnLoadContacts = view.findViewById(R.id.btnLoadContacts);

        adapter = new ContactAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        appDatabase = Room.databaseBuilder(
                requireContext().getApplicationContext(),
                AppDatabase.class,
                "contacts_database"
        ).build();

        btnLoadContacts.setOnClickListener(v -> checkPermission());

        loadContactsFromRoom();

        return view;
    }

    private void checkPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_CONTACTS)
                == PackageManager.PERMISSION_GRANTED) {
            readContactsAndSave();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.READ_CONTACTS);
        }
    }

    private void readContactsAndSave() {
        Executors.newSingleThreadExecutor().execute(() -> {
            appDatabase.contactDao().deleteAllContacts();

            Cursor cursor = requireContext().getContentResolver().query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    null,
                    null,
                    null,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
            );

            if (cursor != null) {
                int nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME);
                int phoneIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);

                while (cursor.moveToNext()) {
                    String name = cursor.getString(nameIndex);
                    String phone = cursor.getString(phoneIndex);

                    if (phone != null && !phone.isEmpty()) {
                        appDatabase.contactDao().insertContact(new Contact(name, phone));
                    }
                }
                cursor.close();
            }

            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), "Contacts Saved", Toast.LENGTH_SHORT).show();
                loadContactsFromRoom();
            });
        });
    }

    private void loadContactsFromRoom() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Contact> contactList = appDatabase.contactDao().getAllContacts();

            requireActivity().runOnUiThread(() -> adapter.setContactList(contactList));
        });
    }
}