package com.example.quickcash.controllers;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.firebase.AuthManager;

public class DashboardController {
    private UserModel currentUser;

    public DashboardController(AuthManager authManager) {
        // Default constructor
        currentUser = new UserModel();
        currentUser.setAuthManager(authManager);
    }

    public void getUser(FirebaseCallback<UserModel> callback) {
        currentUser.readDocument(callback);
    }

    public String getUserRole() {
        return currentUser.role != null ? currentUser.role : "Employee";
    }

    public void setUserRole(String role) {
        this.currentUser.role = role;
    }

    public String getUserName() {
        if (currentUser == null) return "Test User";
        return currentUser.name;
    }

    public String getUserEmail() {
        if (currentUser == null) return "user@example.com";
        return currentUser.email;
    }

    public String getUserPhoneNumber() {
        if (currentUser == null) return "123-456-7890";
        return currentUser.phoneNumber;
    }

    public void setCurrentUser(UserModel user) {
        this.currentUser = user;
        if (user != null && user.role != null && !user.role.isEmpty()) {
            this.currentUser.role = user.role;
        }
    }

    public UserModel getCurrentUser() {
        return currentUser;
    }
}
