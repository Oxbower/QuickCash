package com.example.quickcash.utils.validation;

public class userValidation {
    public boolean validateName(String name) {
        return !name.trim().isEmpty() && name.matches("^[A-Z][a-z]+([\\-'\\s][A-Z][a-z]+)*$");
    }

    public boolean validateEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    }

    public boolean validatePassword(String password) {
        return password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z\\d]).{8,}$");
    }

    public boolean validatePhoneNumber(String phone) {
        return phone.matches("^\\d{10}$");
    }

    public boolean validateRole(String role) {
        return !role.equals("Select your role");
    }
}

