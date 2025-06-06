package com.example.quickcash.utils.firebase;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.EnvironmentConstants;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class DatabaseRaw {
    private static final String FIREBASE_DB_URL = EnvironmentConstants.FIREBASE_DB_URL;

    private static DatabaseReference parseReference(String collection, @Nullable List<String> nestedDocument) {
        DatabaseReference collectionReference = FirebaseDatabase.getInstance(FIREBASE_DB_URL).getReference(collection);

        if (nestedDocument != null) {
            Iterator<String> iterator = nestedDocument.iterator();

            while (iterator.hasNext()) {
                String document = iterator.next();
                collectionReference = collectionReference.child(document);
            }
        }

        return collectionReference;
    }

    /**
     * Writes to the database, allows for nested documents by providing the name of the documents in the
     * nestedDocument list, i.e., Posts -> Users -> Completed.
     *
     * @param collection name of the table the document is going to be sent to.
     * @param nestedDocument name of the documents inside the collection, this can be nested by providing more strings.
     * @param object the model to be sent to the database for storage.
     * */
    public static <T> void writeDatabase(String collection, List<String> nestedDocument, T object) {
        DatabaseReference collectionReference = parseReference(collection, nestedDocument);

        collectionReference.setValue(object).addOnSuccessListener(aVoid -> {
            Log.d(EnvironmentConstants.FIREBASE_TAG, String.format("Successful write to DB in collection %s", collection));
        }).addOnFailureListener(e -> {
            Log.e(EnvironmentConstants.FIREBASE_TAG, String.format("Failed write to DB in collection %s", collection));
        });
    }

    /**
     * Static read from the database, keeps at present snapshot of provided model, allows nested querying by providing
     * the name of the documents in the nestedDocument list, i.e., Posts -> Users -> Completed.
     *
     * @param collection name of the table the document is inside of.
     * @param callback data callback function so the returned values by the database can be read
     * @param nestedDocument document to get inside of a collection can read from nested documents by providing correct
     *                       document name in the list.
     * @param object the model to be keeping track of.
     * */
    public static <T> void readDatabaseStaticSingleValue(String collection, FirebaseCallback<T> callback, List<String> nestedDocument, Class<T> object) {
        DatabaseReference collectionReference = parseReference(collection, nestedDocument);

        collectionReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                T document = snapshot.getValue(object);
                callback.onSuccess(document);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.toException());
            }
        });
    }

    /**
     * Dynamic read from the database, listens for changes in the document and reflects changes in the model, allows
     * nested querying by providing the name of the documents in the nestedDocument list, i.e., Post -> Users -> Completed.
     *
     * @param collection name of the table the document is inside of.
     * @param callback data callback function so the returned values by the database can be read
     * @param nestedDocument document to get inside of a collection can read from nested documents by providing correct
     *                       document name in the list.
     * @param object the model to be keeping track of.
     * */
    public static <T> void readDatabaseActiveSingleValue(String collection, FirebaseCallback<T> callback, List<String> nestedDocument, Class<T> object) {
        DatabaseReference collectionReference = parseReference(collection, nestedDocument);

        collectionReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                T document = snapshot.getValue(object);
                callback.onSuccess(document);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.toException());
            }
        });
    }

    /**
     * Dynamic read of an entire collection from the database, listen for changes in the collection adn reflect changes in the model,
     * allows nested querying by providing the name of the documents in the nestedDocument list, i.e., Post -> Users -> Completed.
     *
     * @param collection name of the table the document is inside of.
     * @param callback data callback function so the returned values by the database can be read
     * @param nestedDocument document to get inside of a collection can read from nested documents by providing correct
     *                       document name in the list.
     * @param object the model to be keeping track of.
     * */
    public static <T> void readDatabaseActiveCollection(String collection, FirebaseCallback<List<T>> callback, List<String> nestedDocument, Class<T> object) {
        DatabaseReference collectionReference = parseReference(collection, nestedDocument);

        collectionReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<T> objectList = new ArrayList<>();

                for (DataSnapshot document: snapshot.getChildren()) {
                    T parsedDocument = document.getValue(object);

                    if (parsedDocument != null) {
                        objectList.add(parsedDocument);
                    }
                }

                callback.onSuccess(objectList);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.toException());
            }
        });
    }

    /**
     * Static read of an entire collection from the database, does not listen for changes in the collection,
     * allows nested querying by providing the name of the documents in the nestedDocument list, i.e., Post -> Users -> Completed.
     *
     * @param collection name of the table the document is inside of.
     * @param callback data callback function so the returned values by the database can be read
     * @param nestedDocument document to get inside of a collection can read from nested documents by providing correct
     *                       document name in the list.
     * @param object the model to be keeping track of.
     * */
    public static <T> void readDatabaseStaticCollection(String collection, FirebaseCallback<List<T>> callback, List<String> nestedDocument, Class<T> object) {
        DatabaseReference collectionReference = parseReference(collection, nestedDocument);

        collectionReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<T> objectList = new ArrayList<>();

                for (DataSnapshot document: snapshot.getChildren()) {
                    T parsedDocument = document.getValue(object);

                    if (parsedDocument != null) {
                        objectList.add(parsedDocument);
                    }
                }
                
                callback.onSuccess(objectList);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.toException());
            }
        });
    }
}
