package com.example.quickcash.models;

import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.DatabaseCollections;
import com.example.quickcash.utils.firebase.DatabaseRaw;
import com.example.quickcash.utils.firebase.AuthManager;
import com.google.firebase.database.Exclude;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class UserModel extends BaseModel<UserModel> implements Serializable {
    @Exclude
    public String password; // This does not get saved to the database; only here to lessen args.
    public String email;
    public String phoneNumber;
    public String name;
    public String role;

    public UserModel() {}

    public void setUserModel(String email, String password, String name, String phoneNumber, String role) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.role = role;
    }

    public void writeDocument(FirebaseCallback<UserModel> callback) {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(user.getUID());
        DatabaseRaw.writeDatabase(DatabaseCollections.USER_COLLECTION, callback, nestedDoc, this);
    }

    public void readDocument(FirebaseCallback<UserModel> callback, Class<UserModel> objectClass) {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(user.getUID());
        DatabaseRaw.readDatabaseStaticSingleValue(DatabaseCollections.USER_COLLECTION, callback, nestedDoc, objectClass);
    }

    public String getUID() {
        return user.getUID();
    }
}
