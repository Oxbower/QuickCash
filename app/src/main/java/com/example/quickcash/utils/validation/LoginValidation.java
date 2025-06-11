package com.example.quickcash.utils.validation;

import android.util.Log;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.firebase.UserAccount;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;

public class LoginValidation {
    UserValidation userValidation = new UserValidation();
    UserAccount account = new UserAccount();
    public boolean isValidEmail(String email) {
        return email.matches("(?i)^[a-z0-9+_.-]+@[a-z0-9.-]+\\.[a-z]{2,6}$");
    }

    public boolean isValidPassword(String password) {
        return password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z\\d]).{8,}$");
    }

    public boolean isValidRole(String role) {
        return !role.equals("Select your role");
    }

    public boolean isMatchingCredentials(UserModel user, String email, String role) {
        return account.isUserLoggedIn();
    }
}
