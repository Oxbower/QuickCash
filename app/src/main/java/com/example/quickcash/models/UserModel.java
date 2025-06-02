package com.example.quickcash.models;

import com.example.quickcash.utils.constants.DatabaseCollections;
import com.example.quickcash.utils.firebase.DatabaseRaw;
import com.example.quickcash.utils.firebase.UserAccount;

import java.io.Serializable;

public class UserModel extends BaseModel implements Serializable {
    public String email;
    public String phone_number;
    public String name;
    public String role;

    public UserModel (UserAccount user, String email, String name, String phone_number, String role) {
        this.user = user;
        this.email = email;
        this.name = name;
        this.phone_number = phone_number;
        this.role = role;

        writeDocument();
    }

    public void writeDocument() {
        DatabaseRaw.writeDatabase(DatabaseCollections.USER_COLLECTION, this);
    }

    public void readDocument() {

    }
}
