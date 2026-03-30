package com.example.contactsroomapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.room.Room;

import java.util.concurrent.Executors;

public class AddContactFragment extends Fragment {

    private AppDatabase appDatabase;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_contact, container, false);

        EditText etName = view.findViewById(R.id.etName);
        EditText etPhone = view.findViewById(R.id.etPhone);
        View btnAddContact = view.findViewById(R.id.btnAddContact);

        appDatabase = Room.databaseBuilder(
                requireContext().getApplicationContext(),
                AppDatabase.class,
                "contacts_database"
        ).build();

        btnAddContact.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone)) {
                Toast.makeText(requireContext(), "Enter name and phone", Toast.LENGTH_SHORT).show();
                return;
            }

            Executors.newSingleThreadExecutor().execute(() -> {
                appDatabase.contactDao().insertContact(new Contact(name, phone));

                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Contact Added", Toast.LENGTH_SHORT).show();
                    NotificationHelper.showNotification(requireContext());
                    etName.setText("");
                    etPhone.setText("");
                });
            });
        });

        return view;
    }
}