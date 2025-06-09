package com.example.quickcash.utils.validation;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.firebase.UserAccount;

public class DashboardValidation {
    public boolean isLoggedIn(UserAccount user) {
        return false;
    }

    public String isUserType(UserModel user) {
        return "role";
    }
}
