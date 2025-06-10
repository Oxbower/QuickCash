package com.example.quickcash.controllers;

import android.util.Log;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.constants.EnvironmentConstants;
import com.example.quickcash.utils.firebase.UserAccount;

public class AccountCreationController {
    private final UserAccount authAccount;

    public AccountCreationController(UserAccount authAccount) {
        this.authAccount = authAccount;
    }

    public void logout() {
        this.authAccount.logoutAccount();
    }
}
