package com.example.quickcash.activities;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.DashboardController;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.firebase.AuthManager;

public class AccountSettings extends RunApp {
    private Context viewContext;
    private DashboardController controller;
    private UserController userController;
    private TextView accountName;
    private EditText nameField;
    private EditText emailField;
    private Button editButton;
    private Button changePasswordButton;
    private Button addPayPalButton;
    private ImageButton logoutButton;
    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;

    private boolean isEditing = false;
    private boolean isTestMode = false;

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.account_settings);
        setViewCompat(this);

        this.initializeUI();
        this.setupListeners();

        String userRole = getIntent().getStringExtra("USER_ROLE");
        String userName = getIntent().getStringExtra("USER_NAME");
        String userEmail = getIntent().getStringExtra("USER_EMAIL");

        boolean isDebug = getIntent().getBooleanExtra("DEBUG", true) && EnvironmentSettings.DEBUG;
        isTestMode = isDebug;

        if (!isDebug) {
            this.dependencyInjection();
            this.onLoad();
        } else {
            if (userRole.equals("Employer")) {
                showEmployerFavorites();
            } else {
                showEmployeeFavorites();
            }

            accountName.setText(userName);
            nameField.setText(userName);
            emailField.setText(userEmail);
        }
    }

    private void initializeUI() {
        accountName = findViewById(R.id.accountName);
        nameField = findViewById(R.id.nameField);
        emailField = findViewById(R.id.emailField);

        editButton = findViewById(R.id.editButton);
        changePasswordButton = findViewById(R.id.changePasswordButton);
        addPayPalButton = findViewById(R.id.addPayPalButton);

        logoutButton = findViewById(R.id.logoutButton);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
    }

    private void setupListeners() {
        editButton.setOnClickListener(v -> toggleEditMode());

        changePasswordButton.setOnClickListener(v -> {
            // To be implemented in iteration 3.
        });

        addPayPalButton.setOnClickListener(v -> {
            // To be implemented in iteration 3.
        });

        logoutButton.setOnClickListener(v -> {
            userController.logout();
            moveToLoginActivity(this);
        });

        homeButton.setOnClickListener(v -> {
            moveToDashboardActivity(this);
        });

        profileButton.setOnClickListener(v -> {
            moveToAccountSettingsActivity(this);
        });

        // Refactor to handle createPostButton -KP.
        postingsButton.setOnClickListener(v -> {
            moveToJobPostActivity(this);
        });

        //postingsButton.setOnClickListener(v -> {
            //moveToJobSearcActivity(this);
        //});

        findViewById(R.id.userPicture).setOnClickListener(v -> {
            // To be implemented in iteration 3.
        });
    }

    private void dependencyInjection() {
        // Used when regularly running app.
        this.controller = new DashboardController(this.authManager);
        this.userController = new UserController(this.authManager);
    }

    public void dependencyInjection(AuthManager authManager, DashboardController dashboardController, UserController userController) {
        // Used when testing with mocks.
        this.authManager = authManager;
        this.controller = dashboardController;
        this.userController = userController;
        this.isTestMode = true;

        if (controller != null && controller.getCurrentUser() != null) {
            UserModel user = controller.getCurrentUser();
            setupRoleBasedUI(user);
        } else {
            showEmployeeFavorites();
        }

        this.onLoad();
    }

    private void toggleEditMode() {
        // To be implemented in iteration 3.
    }

    private void showEmployeeFavorites() {
        LinearLayout favoriteJobTypes = findViewById(R.id.favoriteJobTypes);
        LinearLayout favoriteEmployers = findViewById(R.id.favoriteEmployers);
        LinearLayout favoriteEmployees = findViewById(R.id.favoriteEmployees);

        if (favoriteJobTypes != null) {
            favoriteJobTypes.setVisibility(View.VISIBLE);
            favoriteJobTypes.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        if (favoriteEmployers != null) {
            favoriteEmployers.setVisibility(View.VISIBLE);
            favoriteEmployers.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        if (favoriteEmployees != null) favoriteEmployees.setVisibility(View.GONE);
    }

    private void showEmployerFavorites() {
        LinearLayout favoriteJobTypes = findViewById(R.id.favoriteJobTypes);
        LinearLayout favoriteEmployers = findViewById(R.id.favoriteEmployers);
        LinearLayout favoriteEmployees = findViewById(R.id.favoriteEmployees);

        if (favoriteJobTypes != null) favoriteJobTypes.setVisibility(View.GONE);
        if (favoriteEmployers != null) favoriteEmployers.setVisibility(View.GONE);
        if (favoriteEmployees != null) {
            favoriteEmployees.setVisibility(View.VISIBLE);
            favoriteEmployees.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
    }

    private void setupRoleBasedUI(UserModel user) {
        if (user != null && user.role != null) {
            if (user.role.equals("Employer")) {
                showEmployerFavorites();
            } else {
                showEmployeeFavorites();
            }
        }
    }

    public void onLoad() {
        if (controller == null) return;

        FirebaseCallback<UserModel> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<UserModel> response) {
                UserModel user = response.data;

                if (user != null) {
                    controller.setCurrentUser(user);

                    if (accountName != null) accountName.setText(user.name);
                    if (nameField != null) nameField.setText(user.name);
                    if (emailField != null) emailField.setText(user.email);

                    setupRoleBasedUI(user);
                }
            }

            @Override
            public void onError(Response<UserModel> response) {}
        };

        controller.getUser(firebaseResponse);
    }
}
