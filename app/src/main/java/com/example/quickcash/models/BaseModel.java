package com.example.quickcash.models;

import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.firebase.AuthManager;
import com.google.firebase.database.Exclude;

public abstract class BaseModel<T extends BaseModel<T>> {
    @Exclude
    public AuthManager user;

    @Exclude
    public void setAuthManager(AuthManager user) {
        this.user = user;
    }

    public abstract void writeDocument(FirebaseCallback<T> callback);
    public abstract void readDocument(FirebaseCallback<T> callback, Class<T> objectClass);
}
