package com.example.quickcash;

import android.content.Intent;
import android.os.Bundle;

import com.example.quickcash.activities.Dashboard;
import com.example.quickcash.activities.Login;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.lib.Logger;

public class MainActivity extends RunApp {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (isLoggedIn()) {
            moveToDashboardActivity(this);
        }
        else {
            moveToLoginActivity(this);
        }

        finish();
    }

    protected boolean isLoggedIn() {
        try {
            return authManager.isUserLoggedIn();
        }
        catch (Exception e) {
            Logger.info(EnvironmentConstants.FIREBASE_AUTH_TAG, "No login session detected");
            return false;
        }
    }
}