package com.example.quickcash.controllers;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.validation.DashboardValidation;
import java.text.NumberFormat;
import java.util.Locale;

public class DashboardController {
    private UserModel currentUser;
    private final DashboardValidation validator;

    public DashboardController(AuthManager authManager) {
        currentUser = new UserModel();
        currentUser.setAuthManager(authManager);
        validator = new DashboardValidation();
    }

    public void setCurrentUser(UserModel user) {
        this.currentUser = user;
        if (user != null) this.currentUser.role = user.role;
    }

    public void setUserRole(String role) {
        this.currentUser.role = role;
    }

    public void getUser(FirebaseCallback<UserModel> callback) {
        currentUser.readDocument(callback, UserModel.class);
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

    public boolean canViewTotalIncome() {
        return validator.canViewTotalIncome(currentUser);
    }

    public double getTotalIncome() {
        return 0.0;
    }

    public String formatIncome(double income) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.US);
        return formatter.format(income);
    }
}
