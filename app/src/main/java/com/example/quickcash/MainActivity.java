package com.example.quickcash;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import com.example.quickcash.activities.Dashboard;
import com.example.quickcash.activities.Login;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;

public class MainActivity extends RunApp {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (!isLoggedIn()) {
            Intent dashboardIntent = new Intent(this, Dashboard.class);
            dashboardIntent.putExtra("DEBUG", false);
            startActivity(dashboardIntent);
        }
        else {
            startActivity(new Intent(this, Login.class));
        }

        finish();
    }

    protected boolean isLoggedIn() {
        try {
            return authManager.isUserLoggedIn();
        }
        catch (Exception e) {
            Log.e(EnvironmentConstants.FAILED_AUTH, "No login session detected");
            return false;
        }
    }
}