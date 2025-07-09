package com.example.quickcash.models;

import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.firebase.AuthManager;
import com.google.firebase.database.Exclude;

import java.util.List;

public abstract class BaseModel<T extends BaseModel<T>> {
    @Exclude
    public AuthManager authManager;

    @Exclude
    public void setAuthManager(AuthManager user) {
        this.authManager = user;
    }

    public abstract void writeDocument(FirebaseCallback<T> callback);
    public abstract void readDocument(FirebaseCallback<T> callback, List<String> nestedDoc, Class<T> objectClass);
    @Exclude
    public String getUID() {
        return authManager.getUID();
    }
}
