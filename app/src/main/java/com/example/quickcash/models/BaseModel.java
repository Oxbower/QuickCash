package com.example.quickcash.models;

import com.example.quickcash.utils.firebase.UserAccount;
import com.google.firebase.database.Exclude;

public abstract class BaseModel {
    @Exclude
    public UserAccount user;

    @Exclude
    public String getUID() {
        return user.getUID();
    }

    public abstract void writeDocument();
    public abstract void readDocument();
}
