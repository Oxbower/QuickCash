package com.example.quickcash.controllers;

import android.util.Log;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.constants.EnvironmentConstants;
import com.example.quickcash.utils.firebase.UserAccount;
import com.google.firebase.auth.FirebaseUser;

public class AccountCreationController {
    private final UserAccount authAccount;

    public AccountCreationController(UserAccount authAccount) {
        this.authAccount = authAccount;
    }

    public FirebaseUser createNewUser(String email, String password, String name, String phone_number, String role) {
        this.authAccount.createAccount(email, password, task -> {
            if (task.isSuccessful()) {
                this.authAccount.setCurrentUser();

                UserModel user = new UserModel();
                user.setUserModel(
                        this.authAccount,
                        email,
                        name,
                        phone_number,
                        role
                );

                user.writeDocument();

                this.authAccount.sendVerificationEmail();
                Log.d(EnvironmentConstants.FIREBASE_TAG, "Account successfully created");
            } else {
                Log.e(EnvironmentConstants.FIREBASE_TAG, "Failed to create user account");
            }
        });

        return this.authAccount.getCurrentAccount();
    }
}
