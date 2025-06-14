package com.example.quickcash.controllers;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.lib.Logger;

public class UserController {
    private final AuthManager authManager;

    public UserController(AuthManager authManager) {
        this.authManager = authManager;
    }

    public <T> void createNewUser(FirebaseCallback<T> callback, UserModel user) {
        this.authManager.createAccount(user.email, user.password, task -> {
            if (task.isSuccessful()) {
                this.authManager.setCurrentUser();

                user.setAuthManager(this.authManager);
                user.writeDocument();

                this.authManager.sendVerificationEmail();
                Logger.success(EnvironmentConstants.FIREBASE_AUTH_TAG, "Account successfully created");
                callback.onSuccess(new Response<>(true, null, ResponseTypes.SUCCESS));
            } else {
                Logger.error(EnvironmentConstants.FIREBASE_AUTH_TAG, "Failed to create user account");
                callback.onError(new Response<>(false, null, ResponseTypes.SERVER_ERROR));
            }
        });
    }

    public <T> void createNewLogin(FirebaseCallback<T> callback, String email, String password, String role) {
        this.authManager.loginAccount(email, password, task -> {
            // If login is successful
            if (task.isSuccessful()) {
                this.authManager.setCurrentUser();

                // This handles the validation logic after pulling the user role from the backend
                FirebaseCallback<UserModel> userCallback = new FirebaseCallback<>() {
                    @Override
                    public void onSuccess(Response<UserModel> response) {
                        // If user was successfully pulled from the database
                        UserModel user = response.data;
                        String userRole = user.role;

                        if (!authManager.isVerifiedByEmail()) {
                            authManager.logoutAccount();
                            Logger.error(EnvironmentConstants.FIREBASE_AUTH_TAG, "User not verified");
                            callback.onError(new Response<>(false, null, ResponseTypes.FORBIDDEN));
                            return;
                        }

                        if (!userRole.equals(role)) {
                            authManager.logoutAccount();
                            Logger.warning(EnvironmentConstants.FIREBASE_AUTH_TAG, "User role did not match expected role");
                            callback.onError(new Response<>(false, null, ResponseTypes.UNAUTHORIZED));
                        } else {
                            Logger.success(EnvironmentConstants.FIREBASE_AUTH_TAG, "Successful login");
                            callback.onSuccess(new Response<>(true, null, ResponseTypes.SUCCESS));
                        }
                    }

                    @Override
                    public void onError(Response<UserModel> response) {
                        // Returns an error response that fetch from database is unsuccessful
                        callback.onError(new Response<>(false, null, ResponseTypes.SERVER_ERROR));
                    }
                };

                UserModel user = new UserModel();
                user.setAuthManager(this.authManager);
                user.readDocument(userCallback, UserModel.class);
            } else {
                // if login is not successful
                Logger.error(EnvironmentConstants.FIREBASE_AUTH_TAG, "Failed to login");
                callback.onError(new Response<>(false, null, ResponseTypes.SERVER_ERROR));
            }
        });
    }

    public void logout() {
        this.authManager.logoutAccount();
    }

    public <T> void createNewPasswordReset(FirebaseCallback<T> callback, String email) {
        this.authManager.resetPassword(email, task -> {
            if (task.isSuccessful()) {
                Logger.success(EnvironmentConstants.FIREBASE_AUTH_TAG, EnvironmentConstants.SUCCESSFUL_RESET_PASSWORD);
                callback.onSuccess(new Response<>(true, null, ResponseTypes.SUCCESS));
            } else {
                Logger.error(EnvironmentConstants.FIREBASE_DATABASE_TAG, EnvironmentConstants.FAILED_RESET_PASSWORD);
                callback.onError(new Response<>(false, null, ResponseTypes.SERVER_ERROR));
            }
        });
    }
}
