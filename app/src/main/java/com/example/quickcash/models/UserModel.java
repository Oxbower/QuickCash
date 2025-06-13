package com.example.quickcash.models;

import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.DatabaseCollections;
import com.example.quickcash.utils.firebase.DatabaseRaw;
import com.example.quickcash.utils.firebase.AuthManager;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class UserModel extends BaseModel implements Serializable {
    public String email;
    public String phoneNumber;
    public String name;
    public String role;

    public UserModel() {}

    public void setUserModel(String email, String name, String phoneNumber, String role) {
        this.email = email;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.role = role;
    }

    public void setAuthManager(AuthManager user) {
        this.user = user;
    }

    public void writeDocument() {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(user.getUID());
        DatabaseRaw.writeDatabase(DatabaseCollections.USER_COLLECTION, nestedDoc,this);
    }

    public void readDocument(FirebaseCallback<UserModel> callback) {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(user.getUID());
        DatabaseRaw.readDatabaseStaticSingleValue(DatabaseCollections.USER_COLLECTION, callback, nestedDoc, UserModel.class);
    }
}
