package com.example.quickcash.controllers;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.lib.Logger;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class UserController {
    private final AuthManager authManager;

    public UserController(AuthManager authManager) {
        this.authManager = authManager;
    }

    public void createNewUser(FirebaseCallback<UserModel> callback, UserModel user) {
        this.authManager.createAccount(user.email, user.password, task -> {
            if (task.isSuccessful()) {
                this.authManager.setCurrentUser();
                FirebaseCallback<UserModel> userCallback = new FirebaseCallback<>() {
                    @Override
                    public void onSuccess(Response<UserModel> response) {
                        authManager.sendVerificationEmail();
                        Logger.success(EnvironmentConstants.FIREBASE_AUTH_TAG, "Account successfully created");
                        callback.onSuccess(response);
                    }

                    @Override
                    public void onError(Response<UserModel> response) {
                        Logger.error(EnvironmentConstants.FIREBASE_AUTH_TAG, "Failed to create user account");
                        callback.onError(response);
                    }
                };
                user.setAuthManager(this.authManager);
                user.writeDocument(userCallback);
            } else {
                Logger.error(EnvironmentConstants.FIREBASE_AUTH_TAG, "Failed to create user account");
                callback.onError(new Response<>(false, null, ResponseTypes.SERVER_ERROR));
            }
        });
    }

    public void createNewLogin(FirebaseCallback<UserModel> callback, String email, String password, String role) {
        this.authManager.loginAccount(email, password, task -> {
            if (task.isSuccessful()) {
                this.authManager.setCurrentUser();
                FirebaseCallback<UserModel> userCallback = new FirebaseCallback<>() {
                    @Override
                    public void onSuccess(Response<UserModel> response) {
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
                        callback.onError(new Response<>(false, null, ResponseTypes.SERVER_ERROR));
                    }
                };
                UserModel user = new UserModel();
                user.setAuthManager(this.authManager);
                List<String> nestedDoc = new ArrayList<>();
                nestedDoc.add(user.getUID());
                user.readDocument(userCallback, nestedDoc, UserModel.class);
            } else {
                Logger.error(EnvironmentConstants.FIREBASE_AUTH_TAG, "Failed to login");
                callback.onError(new Response<>(false, null, ResponseTypes.SERVER_ERROR));
            }
        });
    }

    public void logout() {
        this.authManager.logoutAccount();
    }

    public void createNewPasswordReset(FirebaseCallback<UserModel> callback, String email) {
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

    public void updateAccountInformation() {
        UserModel currentUserModel = authManager.getUserModel();
        if (currentUserModel == null) {
            Logger.error(EnvironmentConstants.FIREBASE_DATABASE_TAG, "Current UserModel is null, cannot update account information.");
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        if (currentUserModel.name != null && !currentUserModel.name.trim().isEmpty()) {
            updates.put("name", currentUserModel.name.trim());
        }
        if (currentUserModel.phoneNumber != null && !currentUserModel.phoneNumber.trim().isEmpty()) {
            updates.put("phoneNumber", currentUserModel.phoneNumber.trim());
        }
        if (updates.isEmpty()) {
            Logger.warning(EnvironmentConstants.FIREBASE_DATABASE_TAG, "No changes detected for user account update.");
            return;
        }

        currentUserModel.updateUserInformation(updates, new FirebaseCallback<UserModel>() {
            @Override
            public void onSuccess(Response<UserModel> response) {
                Logger.success(EnvironmentConstants.FIREBASE_DATABASE_TAG, "User account information updated successfully.");
            }

            @Override
            public void onError(Response<UserModel> response) {
                Logger.error(EnvironmentConstants.FIREBASE_DATABASE_TAG, "Failed to update user account information: " + response.message);
            }
        });
    }
}