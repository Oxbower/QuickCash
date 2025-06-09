package com.example.quickcash.utils.validation;

import com.example.quickcash.models.UserModel;

public class DashboardValidation {
    public boolean isLoggedIn(UserModel user) {
        return false;
    }

    public String isUserType(UserModel user) {
        return "role";
    }
}
