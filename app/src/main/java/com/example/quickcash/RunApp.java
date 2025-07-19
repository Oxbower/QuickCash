package com.example.quickcash;

import android.content.Context;
import android.content.Intent;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;


import com.example.quickcash.activities.AccountCreation;
import com.example.quickcash.activities.AccountSettings;
import com.example.quickcash.activities.Dashboard;
import com.example.quickcash.activities.ForgotPassword;
import com.example.quickcash.activities.JobPost;
import com.example.quickcash.activities.JobSearch;
import com.example.quickcash.activities.Login;
import com.example.quickcash.activities.PostDetails;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.services.LocationServices;

import com.paypal.android.sdk.payments.PayPalConfiguration;
import com.paypal.android.sdk.payments.PayPalPayment;
import com.paypal.android.sdk.payments.PayPalService;
import com.paypal.android.sdk.payments.PaymentActivity;
import com.paypal.android.sdk.payments.PaymentConfirmation;

import java.math.BigDecimal;

public abstract class RunApp extends AppCompatActivity {
    protected AuthManager authManager;
    protected LocationManager locationManager;
    public LocationServices locationService;
    protected PayPalConfiguration payPalConfiguration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        authManager = new AuthManager();
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        configurePayPal();
    }

    protected void initLocationServices(Context context) {
        locationService = new LocationServices(context, locationManager);
    }

    protected void configurePayPal() {
        payPalConfiguration = new PayPalConfiguration()
                .environment(PayPalConfiguration.ENVIRONMENT_SANDBOX)
                .clientId(BuildConfig.PAYPAL_CLIENT_ID);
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
        accountCreationIntent.putExtra(EnvironmentConstants.DEBUG_TAG, false);
        startActivity(accountCreationIntent);
        finish();
    }

    protected void moveToForgotPassword(Context context) {
        Intent forgotPasswordIntent = new Intent(context, ForgotPassword.class);
        forgotPasswordIntent.putExtra(EnvironmentConstants.DEBUG_TAG, false);
        startActivity(forgotPasswordIntent);
        finish();
    }

    protected void moveToDashboardActivity(Context context) {
        Intent dashboardIntent = new Intent(context, Dashboard.class);
        dashboardIntent.putExtra(EnvironmentConstants.DEBUG_TAG, false);
        startActivity(dashboardIntent);
        finish();
    }

    protected void moveToLoginActivity(Context context) {
        Intent loginIntent = new Intent(context, Login.class);
        loginIntent.putExtra(EnvironmentConstants.DEBUG_TAG, false);
        startActivity(loginIntent);
        finish();
    }

    protected void moveToJobPostActivity(Context context) {
        Intent jobPostIntent = new Intent(context, JobPost.class);
        jobPostIntent.putExtra(EnvironmentConstants.DEBUG_TAG, false);
        startActivity(jobPostIntent);
        finish();
    }

    protected void moveToAccountSettingsActivity(Context context) {
        Intent settingsIntent = new Intent(context, AccountSettings.class);
        settingsIntent.putExtra(EnvironmentConstants.DEBUG_TAG, false);
        startActivity(settingsIntent);
        finish();
    }

    protected void moveToJobSearchActivity(Context context) {
        Intent jobSearchIntent = new Intent(context, JobSearch.class);
        jobSearchIntent.putExtra(EnvironmentConstants.DEBUG_TAG, false);
        startActivity(jobSearchIntent);
        finish();
    }

    protected void showItemDetails(Context context, PostModel selected) {
        Intent detailIntent = new Intent(context, PostDetails.class);
        detailIntent.putExtra("post", selected);
        detailIntent.putExtra(EnvironmentConstants.DEBUG_TAG, false);
        startActivity(detailIntent);
    }
}
