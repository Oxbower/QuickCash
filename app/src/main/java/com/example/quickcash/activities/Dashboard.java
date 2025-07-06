package com.example.quickcash.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.DashboardController;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.lib.Logger;
import com.example.quickcash.utils.validation.DashboardValidation;

public class Dashboard extends RunApp {
    private Context viewContext;
    private DashboardController controller;
    private UserController userController;
    private DashboardValidation validator;
    private TextView welcomeMessage;
    private TextView userName;
    private ImageView userPicture;
    private LinearLayout activePosts;
    private LinearLayout activeJobs;
    private LinearLayout completedJobs;
    private TextView activePostsTitle;
    private TextView activePostsEmpty;
    private TextView activeJobsEmpty;
    private TextView completedJobsEmpty;
    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;
    private ImageButton logoutButton;

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.dashboard);
        setViewCompat(this);
        viewContext = Dashboard.this;
        this.initializeUI();
        this.setupListeners();
        boolean isDebug = getIntent().getBooleanExtra("DEBUG", true) && EnvironmentSettings.DEBUG;
        if (!isDebug) {
            this.dependencyInjection();
            this.onLoad();
            try {
                validator.isLoggedIn(this.authManager);
            } catch (Exception e) {
                Logger.error(EnvironmentConstants.FIREBASE_AUTH_TAG, "Auth Failure: This user is not logged in");
                Intent intent = new Intent(this, Login.class);
                startActivity(intent);
                finish();
            }
        }
    }

    private void initializeUI() {
        welcomeMessage = findViewById(R.id.welcomeMessage);
        userName = findViewById(R.id.userName);
        userPicture = findViewById(R.id.userPicture);
        activePosts = findViewById(R.id.activePosts);
        activeJobs = findViewById(R.id.activeJobs);
        completedJobs = findViewById(R.id.completedJobs);
        activePostsTitle = findViewById(R.id.activePostsTitle);
        activePostsEmpty = findViewById(R.id.activePostsEmpty);
        activeJobsEmpty = findViewById(R.id.activeJobsEmpty);
        completedJobsEmpty = findViewById(R.id.completedJobsEmpty);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
        logoutButton = findViewById(R.id.logoutButton);
    }

    private void setupListeners() {
        homeButton.setOnClickListener(v -> {
            Toast.makeText(this, "Home clicked", Toast.LENGTH_SHORT).show();
        });

        profileButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, AccountSettings.class);
            if (controller != null && controller.getCurrentUser() != null) {
                intent.putExtra("USER_ROLE", controller.getCurrentUser().role);
                intent.putExtra("USER_NAME", controller.getCurrentUser().name);
                intent.putExtra("USER_EMAIL", controller.getCurrentUser().email);
            }
            startActivity(intent);
        });

        postingsButton.setOnClickListener(v -> {
            Toast.makeText(this, "Postings clicked", Toast.LENGTH_SHORT).show();
            if (controller.getUserRole().equalsIgnoreCase("Employer")) moveToJobPostActivity(viewContext);
        });

        logoutButton.setOnClickListener(v -> {
            if (userController != null) {
                userController.logout();
            }
            Intent intent = new Intent(this, Login.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void dependencyInjection() {
        this.controller = new DashboardController(this.authManager);
        this.userController = new UserController(this.authManager);
        this.validator = new DashboardValidation();
    }

    public void dependencyInjection(AuthManager authManager, DashboardController controller, UserController userController) {
        this.authManager = authManager;
        this.controller = controller;
        this.userController = userController;
        this.validator = new DashboardValidation();
        onLoad();
    }

    public void dashboardSwitcher() {
        if (controller == null || controller.getCurrentUser() == null) return;

        String userRole = controller.getUserRole();
        String validatedRole = validator.isUserType(controller.getCurrentUser());
        if (!validatedRole.equals(userRole)) {
            Logger.error(EnvironmentConstants.VALIDATOR_TAG, String.format("Fatal Error: Role: %s is not possible to attain", validatedRole));
            Intent intent = new Intent(this, Login.class);
            startActivity(intent);
            finish();
            return;
        }
        Logger.debug(EnvironmentConstants.ESPRESSO_TAG, "current user role: " + userRole);
        dashboardSwitcher(userRole);
    }

    public void dashboardSwitcher(String userRole) {
        boolean isEmployer = userRole != null && userRole.equalsIgnoreCase("Employer");
        if (activePosts != null) activePosts.setVisibility(isEmployer ? View.VISIBLE : View.GONE);
    }

    public void onLoad() {
        if (controller == null) return;

        FirebaseCallback<UserModel> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<UserModel> response) {
                UserModel user = response.data;
                if (user != null) {
                    controller.setCurrentUser(user);
                    if (userName != null) userName.setText(controller.getUserName());
                    dashboardSwitcher();
                }
            }

            @Override
            public void onError(Response<UserModel> response) {
                Logger.error(EnvironmentConstants.FIREBASE_AUTH_TAG, "Fatal Error: No user attached to login");
            }
        };
        controller.getUser(firebaseResponse);
    }
}
