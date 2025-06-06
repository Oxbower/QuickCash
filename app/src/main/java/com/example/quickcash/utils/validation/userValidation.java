package com.example.quickcash.utils.validation;

public class userValidation {
    public boolean validateName(String name) {
        return name != null && !name.trim().isEmpty();
    }

    public boolean validateEmail(String email) {
        if (email == null || email.contains(" ")) return false;
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    }

    public boolean validatePassword(String password) {
        if (password == null || password.contains(" ")) return false;
        return password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z\\d]).{8,}$");
    }

    public boolean validatePhoneNumber(String phone) {
        return phone != null && phone.matches("^\\d{10}$") && !phone.contains(" ");
    }

    public boolean validateRole(String role) {
        return !role.equals("Select your role");
    }
}

