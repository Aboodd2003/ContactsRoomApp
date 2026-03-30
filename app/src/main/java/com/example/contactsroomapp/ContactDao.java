package com.example.contactsroomapp;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ContactDao {

    @Insert
    void insertContact(Contact contact);

    @Query("SELECT * FROM contacts_table")
    List<Contact> getAllContacts();

    @Query("DELETE FROM contacts_table")
    void deleteAllContacts();
}