package com.example.quickcash.utils.validation;

public class UserValidation {
    public boolean validateName(String name) {
        return name.matches("^[A-Za-z]+([\\-'\\s][A-Z][a-z]+)*$");
    }

    public boolean validateEmail(String email) {
        return email.matches("(?i)^[a-z0-9+_.-]+@[a-z0-9.-]+\\.[a-z]{2,6}$");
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

    public boolean validateRadius(int radius) {
        return radius > 0;
    }
}

