package com.example.quickcash.utils.firebase;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.quickcash.models.BaseModel;
import com.example.quickcash.utils.constants.EnvironmentConstants;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Iterator;
import java.util.List;

public final class DatabaseRaw {
    public static final String FIREBASE_DB_URL = EnvironmentConstants.FIREBASE_DB_URL;

    public static <T> void writeDatabase(String collection, List<String> nestedDocument, T object) {
        DatabaseReference collectionReference = FirebaseDatabase.getInstance(FIREBASE_DB_URL).getReference(collection);

        Iterator<String> iterator = nestedDocument.iterator();
        while (iterator.hasNext()) {
            collectionReference.child(iterator.next());
        }

        collectionReference.setValue(object).addOnSuccessListener(aVoid -> {
            Log.d(EnvironmentConstants.FIREBASE_TAG, String.format("Successful Write to DB in collection %s", collection));
        }).addOnFailureListener(e -> {
            Log.e(EnvironmentConstants.FIREBASE_TAG, String.format("Failed Write to DB in collection %s", collection));
        });
    }

    public static <T> void readDatabaseSingleValueEvent(String collection, T object) {
        DatabaseReference collectionReference = FirebaseDatabase.getInstance(FIREBASE_DB_URL).getReference(collection);

        BaseModel user = (BaseModel) object;
        String uid = user.getUID();

        collectionReference.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    public static <T> void readDatabaseActiveEvent(String collection, T object) {
        DatabaseReference collectionReference = FirebaseDatabase.getInstance(FIREBASE_DB_URL).getReference(collection);

        BaseModel user = (BaseModel) object;
        String uid = user.getUID();

        collectionReference.child(uid).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
}
