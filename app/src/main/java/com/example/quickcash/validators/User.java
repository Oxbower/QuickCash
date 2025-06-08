package com.example.quickcash.validators;

public class User {
    public String email;
    public String password;
    public String role;

    public User() {
        // Constructor.
    }

    public User(String email, String password, String role) {
        this.email = email;
        this.password = password;
        this.role = role;
    }
}
