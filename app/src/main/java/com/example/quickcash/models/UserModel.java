package com.example.quickcash.models;

import com.example.quickcash.utils.constants.DatabaseCollections;
import com.example.quickcash.utils.firebase.DatabaseRaw;
import com.example.quickcash.utils.firebase.UserAccount;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class UserModel extends BaseModel implements Serializable {
    public String email;
    public String phoneNumber;
    public String name;
    public String role;

    public UserModel () {}

    public void setUserModel(UserAccount user, String email, String name, String phoneNumber, String role) {
        this.user = user;
        this.email = email;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.role = role;
    }

    public void writeDocument() {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(user.getUID());
        DatabaseRaw.writeDatabase(DatabaseCollections.USER_COLLECTION, nestedDoc,this);
    }

    public void readDocument() {}
}
