package com.example.quickcash.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.DashboardController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.validation.DashboardValidation;

public class Dashboard extends RunApp {
    public DashboardController controller;
    public DashboardValidation validator;

    // UI components
    private TextView welcomeMessage;
    private TextView userName;
    private ImageView userPicture;
    private LinearLayout currentJobs;
    private LinearLayout activeJobs;
    private LinearLayout completedJobs;
    private TextView currentJobsTitle;
    private TextView currentJobsEmpty;
    private TextView activeJobsEmpty;
    private TextView completedJobsEmpty;
    private Button homeButton;
    private Button userButton;
    private Button searchButton;
    private Button logoutButton;

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.dashboard);
        setViewCompat(this);

        initializeUI();
        setupListeners();

        boolean isDebug = getIntent().getBooleanExtra("DEBUG", true) && EnvironmentSettings.DEBUG;

        if (!isDebug) {
            dependencyInjection();
            onLoad();

            try {
                validator.isLoggedIn(this.authManager);
            }
            catch (Exception e) {
                Log.e(EnvironmentConstants.FAILED_AUTH, "Auth Failure: This user is not logged in");
                startActivity(new Intent(this, Login.class));
                finish();
            }
        }
    }

    private void initializeUI() {
        // Find all the views
        welcomeMessage = findViewById(R.id.welcomeMessage);
        userName = findViewById(R.id.userName);
        userPicture = findViewById(R.id.userPicture);
        currentJobs = findViewById(R.id.currentJobs);
        activeJobs = findViewById(R.id.activeJobs);
        completedJobs = findViewById(R.id.completedJobs);
        completedJobs = findViewById(R.id.completedJobs);
        currentJobsTitle = findViewById(R.id.currentJobsTitle);
        currentJobsEmpty = findViewById(R.id.currentJobsEmpty);
        activeJobsEmpty = findViewById(R.id.activeJobsEmpty);
        completedJobsEmpty = findViewById(R.id.completedJobsEmpty);
        homeButton = findViewById(R.id.homeButton);
        userButton = findViewById(R.id.userButton);
        searchButton = findViewById(R.id.searchButton);
        logoutButton = findViewById(R.id.logoutButton);
    }

    private void setupListeners() {
        // Set up click listeners for buttons
        homeButton.setOnClickListener(v -> {
            Toast.makeText(this, "Home clicked", Toast.LENGTH_SHORT).show();
        });

        userButton.setOnClickListener(v -> {
            Toast.makeText(this, "Profile clicked", Toast.LENGTH_SHORT).show();
        });

        searchButton.setOnClickListener(v -> {
            Toast.makeText(this, "Search clicked", Toast.LENGTH_SHORT).show();
        });

        logoutButton.setOnClickListener(v -> {
            Toast.makeText(this, "Logout clicked", Toast.LENGTH_SHORT).show();
        });
    }

    public void dependencyInjection() {
        this.controller = new DashboardController(this.authManager);
        this.validator = new DashboardValidation();
    }

    public void dependencyInjection(AuthManager authManager, DashboardController controller) {
        this.authManager = authManager;
        this.controller = controller;
        this.validator = new DashboardValidation();

        onLoad();
    }

    public void dashboardSwitcher() {
        String userRole = controller.getUserRole();
        String validatedRole = validator.isUserType(controller.getCurrentUser());

        if (!validatedRole.equals(userRole)) {
            Log.e(EnvironmentConstants.VALIDATOR_TAG, String.format("Fatal Error: Role: %s is not possible to attain", validatedRole));
            startActivity(new Intent(this, Login.class));
            finish();
        }

        Log.d(EnvironmentConstants.ESPRESSO_TAG, "User Role: " + userRole);
        dashboardSwitcher(userRole);
    }

    public void dashboardSwitcher(String userRole) {
        // Check if we're dealing with an employer
        boolean isEmployer = userRole != null && userRole.equalsIgnoreCase("Employer");

        // Update UI based on role
        if (currentJobsTitle != null) {
            currentJobsTitle.setText(isEmployer ? "Current Postings" : "Current Jobs");
        }

        if (currentJobsEmpty != null) {
            currentJobsEmpty.setText(isEmployer ? "No active postings" : "No active jobs");
        }

        // Show/hide sections based on role
        if (activeJobs != null) {
            activeJobs.setVisibility(isEmployer ? View.VISIBLE : View.GONE);
        }
    }

    public void onLoad() {
        // Get data from the backend
        controller.getUser(new FirebaseCallback<UserModel>() {
            @Override
            public void onSuccess(UserModel data) {
                controller.setCurrentUser(data);

                if (userName != null) {
                    userName.setText(controller.getUserName());
                }

                // Set up dashboard based on role
                dashboardSwitcher();
            }

            @Override
            public void onError(Exception e) {
                Log.e(EnvironmentConstants.FAILED_AUTH, "Fatal Error: No user attached to login");
            }
        });

        // Set initial UI state
        if (welcomeMessage != null) {
            welcomeMessage.setText("Welcome");
        }
    }
}
