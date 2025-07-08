package com.example.quickcash.controllers;

import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.DatabaseCollections;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.firebase.DatabaseRaw;

import java.util.ArrayList;
import java.util.List;

import java.util.ArrayList;
import java.util.List;

public class DashboardController {
    private UserModel currentUser;

    public DashboardController(AuthManager authManager) {
        currentUser = new UserModel();
        currentUser.setAuthManager(authManager);
    }

    public void setCurrentUser(UserModel user) {
        this.currentUser = user;
        if (user != null) this.currentUser.role = user.role;
    }

    public void setUserRole(String role) {
        this.currentUser.role = role;
    }

    public void getUser(FirebaseCallback<UserModel> callback) {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(currentUser.getUID());
        currentUser.readDocument(callback, nestedDoc, UserModel.class);
    }

    public UserModel getCurrentUser() {
        return currentUser;
    }

    public String getUserName() {
        return currentUser.name;
    }

    public String getUserEmail() {
        return currentUser.email;
    }

    public String getUserRole() {
        return currentUser.role;
    }

    public String getUserPhoneNumber() {
        return currentUser.phoneNumber;
    }


    public void getPostByPoster(FirebaseCallback<List<PostModel>> failedToLoadJobs) {
        List<String> nestedPath = new ArrayList<>();
        nestedPath.add(currentUser.getUID());

        DatabaseRaw.readDatabaseActiveCollection(
                DatabaseCollections.POST_COLLECTION,
                failedToLoadJobs,
                nestedPath,
                PostModel.class
        );
    }
}
