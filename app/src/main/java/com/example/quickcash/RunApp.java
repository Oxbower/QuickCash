package com.example.quickcash;

import android.content.Context;
import android.content.Intent;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quickcash.activities.AccountCreation;
import com.example.quickcash.activities.AccountSettings;
import com.example.quickcash.activities.Dashboard;
import com.example.quickcash.activities.ForgotPassword;
import com.example.quickcash.activities.JobPost;
import com.example.quickcash.activities.JobSearch;
import com.example.quickcash.activities.Login;
import com.example.quickcash.activities.PostingDetails;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.services.LocationServices;

public abstract class RunApp extends AppCompatActivity {
    protected AuthManager authManager;
    protected LocationManager locationManager;
    public LocationServices locationService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        authManager = new AuthManager();
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
    }

    protected void initLocationServices(Context context) {
        locationService = new LocationServices(context, locationManager);
    }

    protected void setViewCompat(ComponentActivity activity) {
        EdgeToEdge.enable(activity);
        ViewCompat.setOnApplyWindowInsetsListener(activity.findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void setStatusMessage(String status) {
        TextView statusLabel = findViewById(R.id.statusLabel);
        statusLabel.setText(status);
    }

    protected void moveToAccountCreation(Context context) {
        Intent accountCreationIntent = new Intent(context, AccountCreation.class);
        accountCreationIntent.putExtra("DEBUG", false);
        startActivity(accountCreationIntent);
        finish();
    }

    protected void moveToForgotPassword(Context context) {
        Intent forgotPasswordIntent = new Intent(context, ForgotPassword.class);
        forgotPasswordIntent.putExtra("DEBUG", false);
        startActivity(forgotPasswordIntent);
        finish();
    }

    protected void moveToDashboardActivity(Context context) {
        Intent dashboardIntent = new Intent(context, Dashboard.class);
        dashboardIntent.putExtra("DEBUG", false);
        startActivity(dashboardIntent);
        finish();
    }

    protected void moveToLoginActivity(Context context) {
        Intent loginIntent = new Intent(context, Login.class);
        loginIntent.putExtra("DEBUG", false);
        startActivity(loginIntent);
        finish();
    }

    protected void moveToJobPostActivity(Context context) {
        Intent jobPostIntent = new Intent(context, JobPost.class);
        jobPostIntent.putExtra("DEBUG", false);
        startActivity(jobPostIntent);
        finish();
    }

    protected void moveToAccountSettingsActivity(Context context) {
        Intent settingsIntent = new Intent(context, AccountSettings.class);
        settingsIntent.putExtra("DEBUG", false);
        startActivity(settingsIntent);
        finish();
    }

    protected void moveToJobSearchActivity(Context context) {
        Intent jobSearchIntent = new Intent(context, JobSearch.class);
        jobSearchIntent.putExtra("DEBUG", false);
        startActivity(jobSearchIntent);
        finish();
    }

    protected void showItemDetails(Context context, PostModel selected) {
        Intent detailIntent = new Intent(context, PostingDetails.class);
        detailIntent.putExtra("post", selected);
        detailIntent.putExtra("DEBUG", false);
        startActivity(detailIntent);
    }
}
