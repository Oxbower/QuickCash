package com.example.quickcash.controllers;

import android.content.Context;
import android.location.Location;
import android.location.LocationManager;

import com.example.quickcash.models.FavouriteModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.DatabaseCollections;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.firebase.DatabaseRaw;
import com.example.quickcash.utils.lib.Logger;
import com.example.quickcash.utils.services.LocationServices;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
                        FavouriteModel favouriteModel = new FavouriteModel();
                        favouriteModel.setAuthManager(authManager);
                        favouriteModel.favouriteUsers = new ArrayList<>();
                        favouriteModel.favouriteUsers.add("1");

                        FirebaseCallback<FavouriteModel> favouriteModelCallback = new FirebaseCallback<>() {
                            @Override
                            public void onSuccess(Response<FavouriteModel> response) {}

                            @Override
                            public void onError(Response<FavouriteModel> response) {}
                        };

                        favouriteModel.writeDocument(favouriteModelCallback);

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

    public static void getAllEmployees(FirebaseCallback<List<UserModel>> callback) {
        List<String> nestedDoc = new ArrayList<>();
        DatabaseRaw.readDatabaseStaticCollection(
                DatabaseCollections.USER_COLLECTION,
                new FirebaseCallback<List<UserModel>>() {
                    @Override
                    public void onSuccess(Response<List<UserModel>> response) {
                        List<UserModel> users = response.data;
                        List<UserModel> employees = new ArrayList<>();

                        for (UserModel user : users) {
                            if (FieldConstants.ROLE_TYPES.EMPLOYEE.equals(user.role)) {
                                employees.add(user);
                            }
                        }

                        callback.onSuccess(new Response<>(true, employees, ResponseTypes.SUCCESS));
                    }

                    @Override
                    public void onError(Response<List<UserModel>> response) {
                        callback.onError(new Response<>(false, null, ResponseTypes.NO_CONTENT));
                    }
                },
                nestedDoc,
                UserModel.class
        );
    }

    public void setUserCoordinates(Context context, LocationManager locationManager, String userId) {
        LocationServices locationServices = new LocationServices(context, locationManager);

        locationServices.getCurrentUserLocation(new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<Location> response) {
                Location location = response.data;
                if (location == null) return;

                double latitude = location.getLatitude();
                double longitude = location.getLongitude();

                List<String> nestedDoc = new ArrayList<>();
                nestedDoc.add(userId);

                Map<String, Object> coordinates = new HashMap<>();
                coordinates.put(FieldConstants.UserModelAttributes.LATITUDE, latitude);
                coordinates.put(FieldConstants.UserModelAttributes.LONGITUDE, longitude);
                DatabaseRaw.updateField(DatabaseCollections.USER_COLLECTION, new FirebaseCallback<Void>() {
                    @Override
                    public void onSuccess(Response<Void> response) {
                        Logger.success(EnvironmentConstants.FIREBASE_DATABASE_TAG, EnvironmentConstants.SUCCESSFUL_COORDINATE_UPDATE);
                    }

                    @Override
                    public void onError(Response<Void> response) {
                        Logger.success(EnvironmentConstants.FIREBASE_DATABASE_TAG, EnvironmentConstants.FAILED_COORDINATE_UPDATE);
                    }
                }, nestedDoc, coordinates);
            }

            @Override
            public void onError(Response<Location> response) {
                Logger.success(EnvironmentConstants.LOCATIONS_TAG, EnvironmentConstants.FAILED_LOCATION_RETRIEVAL);
            }
        });
    }
}