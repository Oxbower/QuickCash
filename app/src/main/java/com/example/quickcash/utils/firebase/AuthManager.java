package com.example.quickcash.utils.firebase;

import androidx.annotation.NonNull;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.lib.Logger;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.jetbrains.annotations.NotNull;

public class AuthManager {
    // This class handles all account related functions.
    private static UserModel user;
    private final FirebaseAuth authManager;
    private FirebaseUser currentUser;

    public AuthManager() {
        this.authManager = FirebaseAuth.getInstance();
        this.currentUser = authManager.getCurrentUser();
    }

    public void setCurrentUser() {
        this.currentUser = authManager.getCurrentUser();
    }

    public boolean isUserLoggedIn() {
        return this.currentUser != null;
    }

    public boolean isVerifiedByEmail() {
        // Always call for auth, Firebase does not check this automatically!
        return this.currentUser.isEmailVerified();
    }

    public FirebaseUser getCurrentAccount() {
        return this.currentUser;
    }

    public void setUserModel(UserModel user) {
        this.user = user;
    }

    public UserModel getUserModel() {
        return this.user;
    }

    public String getUID() {
        return this.currentUser.getUid();
    }

    public void createAccount(@NonNull String email, @NonNull String password, @NotNull OnCompleteListener<AuthResult> listener) {
        Logger.debug(EnvironmentConstants.FIREBASE_AUTH_TAG, "Creating user...");
        this.authManager.createUserWithEmailAndPassword(email, password).addOnCompleteListener(listener);
    }

    public void loginAccount(@NonNull String email, @NonNull String password, @NotNull OnCompleteListener<AuthResult> listener) {
        Logger.debug(EnvironmentConstants.FIREBASE_AUTH_TAG, "Logging-in user...");
        this.authManager.signInWithEmailAndPassword(email, password).addOnCompleteListener(listener);
    }

    public void logoutAccount() {
        this.authManager.signOut();
        this.currentUser = null;
    }

    public void resetPassword(@NonNull String email, @NotNull OnCompleteListener<Void> listener) {
        this.authManager.sendPasswordResetEmail(email).addOnCompleteListener(listener);
    }

    public void sendVerificationEmail() {
        this.currentUser.sendEmailVerification().addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                Logger.success(EnvironmentConstants.FIREBASE_AUTH_TAG, "Verification email sent!");
            }
        });
    }
}
