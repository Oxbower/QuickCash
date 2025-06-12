package com.example.quickcash.controllers;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.firebase.UserAccount;

public class DashboardController {
    private UserModel currentUser;
    private String userRole = "employee"; // Default role

    public DashboardController() {
        // Default constructor
        currentUser = new UserModel();
        currentUser.name = "Test User";
        currentUser.email = "user@example.com";
        currentUser.phoneNumber = "123-456-7890";
    }

    public String getUserRole() {
        return userRole;
    }

    public void setUserRole(String role) {
        this.userRole = role;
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
            this.userRole = user.role;
        }
    }

    public UserModel getCurrentUser() {
        return currentUser;
    }
}
