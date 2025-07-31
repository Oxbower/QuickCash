package com.example.quickcash.models;

import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.DatabaseCollections;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.firebase.DatabaseRaw;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class PreferenceModel extends BaseModel<PreferenceModel> implements Serializable {
    public List<String> preferredCategories;

    public PreferenceModel() {}

    public void setPreferenceModel (List<String> preferredCategories) {
        this.preferredCategories = preferredCategories;
    }

    public void writeDocument(FirebaseCallback<PreferenceModel> callback) {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(authManager.getUID());

        DatabaseRaw.writeDatabase(DatabaseCollections.PREFERENCE_COLLECTION, callback, nestedDoc, this);
    }

    public void readDocument(FirebaseCallback<PreferenceModel> callback, List<String> nestedDoc, Class<PreferenceModel> objectClass) {
        DatabaseRaw.readDatabaseStaticSingleValue(DatabaseCollections.PREFERENCE_COLLECTION, callback, nestedDoc, objectClass);
    }

    public void savePreferencesToFirebase(AuthManager authManager, List<String> categories, FirebaseCallback<PreferenceModel> callback) {
        this.setAuthManager(authManager);
        this.setPreferenceModel(categories);
        this.writeDocument(callback);
    }

    public void getPreferencesFromFirebase(AuthManager authManager, FirebaseCallback<PreferenceModel> callback) {
        this.setAuthManager(authManager);
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(authManager.getUID());
        this.readDocument(callback, nestedDoc, PreferenceModel.class);
    }

    public void getPreferencesByUserId(String userId, FirebaseCallback<PreferenceModel> callback) {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(userId);
        this.readDocument(callback, nestedDoc, PreferenceModel.class);
    }
}
