package com.example.quickcash.controllers;

import com.example.quickcash.models.FavouriteModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;

import java.util.ArrayList;
import java.util.List;

public class FavouriteController {
    private final AuthManager authManager;
    private final FavouriteModel favouriteModel;

    public FavouriteController(AuthManager authManager) {
        this.authManager = authManager;
        this.favouriteModel = new FavouriteModel();
        this.favouriteModel.setAuthManager(authManager);
    }

    public void addToFavourites(String favouriteUserId, FirebaseCallback<FavouriteModel> callback) {
        String currentUserId = authManager.getUID();
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(currentUserId);

        favouriteModel.readDocument(new FirebaseCallback<FavouriteModel>() {
            @Override
            public void onSuccess(Response<FavouriteModel> response) {
                FavouriteModel model = response.data;
                if (model == null) {
                    model = new FavouriteModel();
                }

                if (!model.favouriteUsers.contains(favouriteUserId)) {
                    model.favouriteUsers.add(favouriteUserId);
                }

                model.setAuthManager(authManager);
                model.writeDocument(callback);
            }

            @Override
            public void onError(Response<FavouriteModel> response) {
                if (ResponseTypes.NOT_FOUND.equals(response.message)) {
                    FavouriteModel model = new FavouriteModel();
                    model.setAuthManager(authManager);
                    model.favouriteUsers.add(favouriteUserId);
                    model.writeDocument(callback);
                } else {
                    callback.onError(new Response<>(false, null, ResponseTypes.SERVER_ERROR));
                }
            }
        }, nestedDoc, FavouriteModel.class);
    }

    public void getFavourites(FirebaseCallback<FavouriteModel> callback) {
        String currentUserId = authManager.getUID();
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(currentUserId);

        favouriteModel.readDocument(new FirebaseCallback<FavouriteModel>() {
            @Override
            public void onSuccess(Response<FavouriteModel> response) {
                FavouriteModel model = response.data;
                model.setAuthManager(authManager);
                callback.onSuccess(new Response<>(true, model, ResponseTypes.SUCCESS));
            }

            @Override
            public void onError(Response<FavouriteModel> response) {
                if (ResponseTypes.NOT_FOUND.equals(response.message)) {
                    FavouriteModel model = new FavouriteModel();
                    model.setAuthManager(authManager);
                    callback.onSuccess(new Response<>(true, model, ResponseTypes.NOT_FOUND));
                } else {
                    callback.onError(new Response<>(false, null, ResponseTypes.SERVER_ERROR));
                }
            }
        }, nestedDoc, FavouriteModel.class);
    }
}