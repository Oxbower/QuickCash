package com.example.quickcash.controllers;

import android.util.Log;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.firebase.AuthManager;

public class UserController {
    private final AuthManager authAccount;
    public FirebaseCallback<Object> callback;

    public UserController(AuthManager authAccount) {
        this.authAccount = authAccount;
    }

    public void setCallback(FirebaseCallback<Object> callback) {
        this.callback = callback;
    }

    public void createNewUser(String email, String password, String name, String phoneNumber, String role) {
        this.authAccount.createAccount(email, password, task -> {
            if (task.isSuccessful()) {
                this.authAccount.setCurrentUser();

                UserModel user = new UserModel();
                user.setAuthManager(this.authAccount);
                user.setUserModel(email, name, phoneNumber, role);

                user.writeDocument();
                this.authAccount.sendVerificationEmail();
                Log.d(EnvironmentConstants.FIREBASE_TAG, "Account successfully created");
                callback.onSuccess(true);
            } else {
                Log.e(EnvironmentConstants.FIREBASE_TAG, "Failed to create user account");
                callback.onError(new Exception("Failed to create new user in firebase"));
            }
        });
    }

    public void createNewLogin(String email, String password, String role) {
        final String[] userRole = {""};

        this.authAccount.loginAccount(email, password, task -> {
            if (task.isSuccessful()) {
                this.authAccount.setCurrentUser();

                FirebaseCallback<UserModel> userCallback = new FirebaseCallback<>() {
                    @Override
                    public void onSuccess(UserModel data) {
                        userRole[0] = data.role;

                        if (!userRole[0].equals(role)) {
                            authAccount.logoutAccount();
                            Log.d(EnvironmentConstants.FIREBASE_TAG, "User role did not match expected role" + userRole[0]);
                            callback.onError(new Exception("Mismatch roles"));
                        } else {
                            Log.d(EnvironmentConstants.FIREBASE_TAG, "Successful login");
                            callback.onSuccess(true);
                        }

                        Log.d(EnvironmentConstants.FIREBASE_TAG, "User role: " + userRole[0]);
                    }

                    @Override
                    public void onError(Exception e) {}
                };
                UserModel user = new UserModel();
                user.setAuthManager(this.authAccount);
                user.readDocument(userCallback);
            } else {
                Log.e(EnvironmentConstants.FIREBASE_TAG, "Failed to login");
                callback.onError(new Exception("Failed to login"));
            }
        });
    }

    public void logout() {
        this.authAccount.logoutAccount();
    }

    public void createNewPasswordReset(String email) {
        this.authAccount.resetPassword(email, task -> {
            if (task.isSuccessful()) {
                Log.d(EnvironmentConstants.FIREBASE_TAG, EnvironmentConstants.SUCCESSFUL_RESET_PASSWORD);
                callback.onSuccess(true);
            } else {
                Log.e(EnvironmentConstants.FIREBASE_TAG, EnvironmentConstants.FAILED_RESET_PASSWORD);
                callback.onError(new Exception(EnvironmentConstants.FAILED_RESET_PASSWORD));
            }
        });
    }
}
