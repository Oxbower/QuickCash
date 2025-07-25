package com.example.quickcash.models;

import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.DatabaseCollections;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.DatabaseRaw;
import com.google.firebase.database.Exclude;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DatabaseReference;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        nestedDoc.add(authManager.getUID());
        DatabaseRaw.writeDatabase(DatabaseCollections.USER_COLLECTION, callback, nestedDoc, this);
    }

    public void readDocument(FirebaseCallback<UserModel> callback, List<String> nestedDoc, Class<UserModel> objectClass) {
        DatabaseRaw.readDatabaseStaticSingleValue(DatabaseCollections.USER_COLLECTION, callback, nestedDoc, objectClass);
    }

    public String getUID() {
        return authManager.getUID();
    }

    public void updateUserInformation(Map<String, Object> updates, FirebaseCallback<UserModel> callback) {
        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();
        DatabaseReference userRef = rootRef.child(DatabaseCollections.USER_COLLECTION).child(authManager.getUID());
        userRef.updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    callback.onSuccess(new com.example.quickcash.utils.Response<UserModel>(true, null, ResponseTypes.SUCCESS));
                })
                .addOnFailureListener(e -> {
                    callback.onError(new com.example.quickcash.utils.Response<UserModel>(false, null, ResponseTypes.SERVER_ERROR));
                });
    }
}