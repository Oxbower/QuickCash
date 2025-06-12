package com.example.quickcash.utils.firebase;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.quickcash.utils.constants.EnvironmentConstants;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.jetbrains.annotations.NotNull;

public class UserAccount {
    // This class handles all account related functions.
    private final FirebaseAuth authToken;
    private FirebaseUser currentUser;
    private String userRole;

    public UserAccount() {
        this.authToken = FirebaseAuth.getInstance();
        this.currentUser = authToken.getCurrentUser();
        this.userRole = "AAHHHHHH";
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
        //Always call for auth, Firebase does not check this automatically!
        return this.currentUser.isEmailVerified();
    }

    public void setCurrentUser() {
        this.currentUser = authToken.getCurrentUser();
    }

    public boolean isUserLoggedIn() {
        return this.authToken.getCurrentUser() != null;
    }

    public void logoutAccount() {
        // US3-Logout logic.
    }

    public void loginAccount(@NonNull String email, @NonNull String password, @NotNull OnCompleteListener<AuthResult> listener) {
        // Buggy logic? Needs to include role?
        Log.d(EnvironmentConstants.FIREBASE_TAG, "Inside loginAccount");
        this.authToken.signInWithEmailAndPassword(email, password).addOnCompleteListener(listener);
    }

    public String getUID() {
        return this.currentUser.getUid();
    }

    public void createAccount(@NonNull String email, @NonNull String password, @NotNull OnCompleteListener<AuthResult> listener) {
        Log.d(EnvironmentConstants.FIREBASE_TAG, "Inside createAccount");
        this.authToken.createUserWithEmailAndPassword(email, password).addOnCompleteListener(listener);
    }

    public String getUserRole() {
        return this.userRole;
    }

    public void setUserRole() {

    }
}
