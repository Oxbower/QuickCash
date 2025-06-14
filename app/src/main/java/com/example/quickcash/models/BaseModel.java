package com.example.quickcash.models;

import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.firebase.AuthManager;
import com.google.firebase.database.Exclude;

public abstract class BaseModel {
    @Exclude
    public AuthManager user;

    public abstract void writeDocument();
    public abstract <T> void readDocument(FirebaseCallback<T> callback, Class<T> objectClass);
}
