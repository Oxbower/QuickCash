package com.example.quickcash.models;

import com.google.firebase.database.DatabaseError;

public interface DatabaseCallback<T> {
    void onSuccess(T data);
    void onError(DatabaseError e);
}