package com.example.quickcash.utils.validation;


    public class AccountCreationValidation {

        public boolean validateName(String name) {
            return name != null && !name.trim().isEmpty() && !name.contains(" ");
        }

        public boolean validateEmail(String email) {
            if (email == null || email.contains(" ")) return false;
            return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
        }

        public boolean validatePassword(String password) {
            if (password == null || password.contains(" ")) return false;
            return password.length() >= 8
                    && password.matches(".*[A-Z].*")
                    && password.matches(".*[a-z].*")
                    && password.matches(".*\\d.*")
                    && password.matches(".*[!@#$%^&*()_+=\\-{}\\[\\]:\";'<>?,./].*");
        }

        public boolean validatePhoneNumber(String phone) {
            return phone != null && phone.matches("^\\d{10}$") && !phone.contains(" ");
        }

        public boolean validateRole(String role) {
            return role != null && !role.trim().isEmpty() && !role.equals("Select your role");
        }
    }

