package com.example.quickcash.validators;

import com.google.firebase.auth.FirebaseAuth;

public class LoginValidator {
    private final FirebaseAuth firebaseAuth;

    public LoginValidator(FirebaseAuth firebaseAuth) {
        this.firebaseAuth = firebaseAuth;
    }

    public boolean isValidEmail(String email) {
        return false;
    }

    public boolean isValidPassword(String password) {
        return false;
    }

    public boolean isValidRole(String role) {
        return false;
    }

    public boolean isMatchingCredentials(User user) {
        return false;
    }
}
