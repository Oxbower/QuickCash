package com.example.quickcash.utils.firebase;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.jetbrains.annotations.NotNull;

public class AuthManager {
    // This class handles all account related functions.
    private final FirebaseAuth authManager;
    private FirebaseUser currentUser;

    public AuthManager() {
        this.authManager = FirebaseAuth.getInstance();
        this.currentUser = authManager.getCurrentUser();
    }

    public void sendVerificationEmail() {
        this.currentUser.sendEmailVerification().addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                Log.d(EnvironmentConstants.FIREBASE_TAG, "Verification email sent!");
            }
        });
    }

    public boolean isVerifiedByEmail() {
        // Always call for auth, Firebase does not check this automatically!
        return this.currentUser.isEmailVerified();
    }

    public void setCurrentUser() {
        this.currentUser = authManager.getCurrentUser();
    }

    public boolean isUserLoggedIn() {
        return this.currentUser != null;
    }

    public FirebaseUser getCurrentAccount() {
        return this.currentUser;
    }

    public void logoutAccount() {
        // US3-Logout logic.
        this.authManager.signOut();
        this.currentUser = null;
    }

    public void loginAccount(@NonNull String email, @NonNull String password, @NotNull OnCompleteListener<AuthResult> listener) {
        Log.d(EnvironmentConstants.FIREBASE_TAG, "Inside loginAccount");
        this.authManager.signInWithEmailAndPassword(email, password).addOnCompleteListener(listener);
    }

    public String getUID() {
        return this.currentUser.getUid();
    }

    public void createAccount(@NonNull String email, @NonNull String password, @NotNull OnCompleteListener<AuthResult> listener) {
        Log.d(EnvironmentConstants.FIREBASE_TAG, "Inside createAccount");
        this.authManager.createUserWithEmailAndPassword(email, password).addOnCompleteListener(listener);
    }

    public void resetPassword(@NonNull String email, @NonNull OnCompleteListener<Void> listener) {
        this.authManager.sendPasswordResetEmail(email).addOnCompleteListener(listener);
    }
}
