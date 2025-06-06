package com.example.quickcash.controllers;

import android.util.Log;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.EnvironmentConstants;
import com.example.quickcash.utils.firebase.UserAccount;

public class AccountCreationController {
    private final UserAccount authAccount;
    public FirebaseCallback<Object> callback;

    public AccountCreationController(UserAccount authAccount) {
        this.authAccount = authAccount;
    }

    public void setCallback (FirebaseCallback<Object> callback) {
        this.callback = callback;
    }

    public void createNewUser(String email, String password, String name, String phoneNumber, String role) {
        this.authAccount.createAccount(email, password, task -> {
            if (task.isSuccessful()) {
                this.authAccount.setCurrentUser();

                UserModel user = new UserModel();

                user.setUserModel(
                        this.authAccount,
                        email,
                        name,
                        phoneNumber,
                        role
                );

                user.writeDocument();
                this.authAccount.sendVerificationEmail();
                Log.d(EnvironmentConstants.FIREBASE_TAG, "Account successfully created");
                callback.onSuccess(true);
            }
            else {
                Log.e(EnvironmentConstants.FIREBASE_TAG, "Failed to create user account");
                callback.onError(new Exception("Failed to create new user in firebase"));
            }
        });
    }
}
