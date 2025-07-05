package com.example.quickcash;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;

import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.lib.Logger;
import com.example.quickcash.utils.services.LocationServices;

public class MainActivity extends RunApp {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //location permission request
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    EnvironmentConstants.REQUEST_LOCATION_PERMISSION);
        } else {
            changeActivity();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == EnvironmentConstants.REQUEST_LOCATION_PERMISSION &&
            grantResults.length > 0 &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            changeActivity();
        } else {
            Toast.makeText(this, "Location permission required.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    protected void changeActivity() {
        initLocationServices(this);

        if (isLoggedIn()) {
            moveToDashboardActivity(this);
        } else {
            moveToLoginActivity(this);
        }

        finish();
    }

    protected boolean isLoggedIn() {
        try {
            return authManager.isUserLoggedIn();
        } catch (Exception e) {
            Logger.info(EnvironmentConstants.FIREBASE_AUTH_TAG, "No login session detected");
            return false;
        }
    }
}