package com.example.quickcash.activities;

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
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.firebase.AuthManager;

public class AccountSettings extends RunApp {
    private UserController userController;
    private UserModel userModel;

    private TextView accountName;
    private EditText nameField;
    private EditText emailField;
    private Button editButton;
    private Button resetPasswordButton;
    private Button addPayPalButton;
    private ImageButton logoutButton;
    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.account_settings);
        setViewCompat(this);

        this.initializeUI();

        boolean isDebug = getIntent().getBooleanExtra("DEBUG", true) && EnvironmentSettings.DEBUG;

        if (!isDebug) {
            userModel = getIntent().getSerializableExtra("user_model", UserModel.class);
            this.setupListeners();
            this.dependencyInjection();

            if (userModel.role.equals("Employer")) {
                showEmployerFavorites();
            } else {
                showEmployeeFavorites();
            }

            accountName.setText(userModel.name);
            nameField.setText(userModel.name);
            emailField.setText(userModel.email);
        }
    }

    private void initializeUI() {
        accountName = findViewById(R.id.accountName);
        nameField = findViewById(R.id.nameField);
        emailField = findViewById(R.id.emailField);

        editButton = findViewById(R.id.editButton);
        resetPasswordButton = findViewById(R.id.resetPasswordButton);
        addPayPalButton = findViewById(R.id.addPayPalButton);

        logoutButton = findViewById(R.id.logoutButton);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
    }

    private void setupListeners() {
        editButton.setOnClickListener(v -> toggleEditMode());

        resetPasswordButton.setOnClickListener(v -> {
            // To be implemented in iteration 3.
        });

        addPayPalButton.setOnClickListener(v -> {
            // To be implemented in iteration 3.
        });

        logoutButton.setOnClickListener(v -> {
            userController.logout();
            moveToLoginActivity(this);
        });

        homeButton.setOnClickListener(v -> moveToDashboardActivity(this));

        profileButton.setOnClickListener(v -> moveToAccountSettingsActivity(this));

        postingsButton.setOnClickListener(v -> {
            if (userModel.role.equals("Employer")) moveToJobPostActivity(this);
            //if (userRole.equals("Employee")) moveToJobSearchActivity(this);
        });

        findViewById(R.id.userPicture).setOnClickListener(v -> {
            // To be implemented in iteration 3.
        });
    }

    private void dependencyInjection() {
        // Used when regularly running app.
        this.userController = new UserController(this.authManager);
        setupRoleBasedUI(this.userModel);
    }

    public void dependencyInjection(AuthManager authManager, UserController controller, UserModel user) {
        // Used when testing with mocks.
        this.userController = controller;
        this.authManager = authManager;
        this.userModel = user;

        setupRoleBasedUI(this.userModel);
        setupListeners();
        accountName.setText(userModel.name);
        nameField.setText(userModel.name);
        emailField.setText(userModel.email);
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
}
