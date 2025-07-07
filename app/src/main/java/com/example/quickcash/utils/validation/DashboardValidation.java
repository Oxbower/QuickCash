package com.example.quickcash.utils.validation;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.firebase.AuthManager;

public class DashboardValidation {
    public boolean isLoggedIn(AuthManager authManager) {
        return authManager.isUserLoggedIn();
    }

    public String isUserType(UserModel user) {
        return user.role;
    }

    public boolean canViewTotalIncome(UserModel user) {
        return isUserType(user).equals("Employee");
    }
}
