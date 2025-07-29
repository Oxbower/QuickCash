package com.example.quickcash.models;

import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.DatabaseCollections;
import com.example.quickcash.utils.firebase.DatabaseRaw;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class FavouriteModel extends BaseModel<FavouriteModel> implements Serializable {

    public List<String> favouriteUsers = new ArrayList<>();

    public FavouriteModel() {}

    public void setFavouriteUsers(List<String> favouriteUsers) {
        this.favouriteUsers = favouriteUsers;
    }

    @Override
    public void writeDocument(FirebaseCallback<FavouriteModel> callback) {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(authManager.getUID());
        DatabaseRaw.writeDatabase(DatabaseCollections.FAVOURITE_COLLECTION, callback, nestedDoc, this);
    }

    @Override
    public void readDocument(FirebaseCallback<FavouriteModel> callback, List<String> nestedDoc, Class<FavouriteModel> objectClass) {
        DatabaseRaw.readDatabaseStaticSingleValue(DatabaseCollections.FAVOURITE_COLLECTION, callback, nestedDoc, objectClass);
    }
}
