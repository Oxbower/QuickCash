package com.example.quickcash.models;

import com.example.quickcash.utils.firebase.AuthManager;
import com.google.firebase.database.Exclude;

public abstract class BaseModel {
    @Exclude
    public AuthManager user;

    @Exclude
    public String getUID() {
        return user.getUID();
    }
}
