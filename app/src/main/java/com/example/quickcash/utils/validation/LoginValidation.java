package com.example.quickcash.utils.validation;

public class LoginValidation {
    // Collapse this into UserValidation -KP.
    UserValidation inputValidator = new UserValidation();

    public boolean isValidEmail(String email) {
        return inputValidator.validateEmail(email);
    }

    public boolean isValidPassword(String password) {
        return inputValidator.validatePassword(password);
    }

    public boolean isValidRole(String role) {
        return inputValidator.validateRole(role);
    }
}
