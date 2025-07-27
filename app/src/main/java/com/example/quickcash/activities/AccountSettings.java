package com.example.quickcash.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast; // Import Toast
import androidx.recyclerview.widget.RecyclerView;
import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.firebase.AuthManager;

public class AccountSettings extends RunApp {
    private UserController userController;
    private UserModel userModel;
    private LinearLayout favoriteJobCategories;
    private LinearLayout favoriteUsers;
    private TextView statusLabel;
    private TextView accountName;
    private TextView userRating;
    private TextView favUsersTitle;
    private EditText nameField;
    private EditText emailField;
    private EditText phoneField; // Added phoneField
    private Button editButton;
    private Button saveButton; // Added saveButton
    private Button resetPasswordButton;
    private Button addPayPalButton;
    private ImageButton logoutButton;
    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;
    private RecyclerView userRecycler;

    private boolean isEditing = false; // Added state variable for edit mode

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.account_settings);
        setViewCompat(this);
        this.initializeUI();

        // Set initial state for input fields and save button
        nameField.setEnabled(false);
        emailField.setEnabled(false);
        phoneField.setEnabled(false);
        saveButton.setEnabled(false);

        boolean isDebug = getIntent().getBooleanExtra(EnvironmentConstants.DEBUG_TAG, true) && EnvironmentSettings.DEBUG;
        if (!isDebug) {
            userModel = this.authManager.getUserModel();
            this.setupListeners();
            this.dependencyInjection();
            accountName.setText(userModel.name);
            userRating.setText(userModel.getPercentPositive());
            nameField.setText(userModel.name);
            emailField.setText(userModel.email);
            // Assuming phone number is also part of UserModel and needs to be displayed
            if (userModel.phoneNumber != null) {
                phoneField.setText(userModel.phoneNumber);
            }
        }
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
        userRating.setText(userModel.getPercentPositive());
        nameField.setText(userModel.name);
        emailField.setText(userModel.email);
        // Assuming phone number is also part of UserModel and needs to be displayed
        if (userModel.phoneNumber != null) {
            phoneField.setText(userModel.phoneNumber);
        }
    }

    private void initializeUI() {
        userRating = findViewById(R.id.userRating);
        favoriteJobCategories = findViewById(R.id.favoriteJobTypes);
        favoriteUsers = findViewById(R.id.favoriteUsers);
        statusLabel = findViewById(R.id.statusLabel);
        accountName = findViewById(R.id.accountName);
        favUsersTitle = findViewById(R.id.favouriteUsersTitle);
        nameField = findViewById(R.id.nameField);
        emailField = findViewById(R.id.emailField);
        phoneField = findViewById(R.id.phoneField);
        editButton = findViewById(R.id.editButton);
        saveButton = findViewById(R.id.saveButton);
        resetPasswordButton = findViewById(R.id.resetPasswordButton);
        addPayPalButton = findViewById(R.id.addPayPalButton);
        logoutButton = findViewById(R.id.logoutButton);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
        userRecycler = findViewById(R.id.usersRecyclerView);
    }

    private void setupListeners() {
        editButton.setOnClickListener(v -> toggleEditMode());
        saveButton.setOnClickListener(v -> saveAccountInformation());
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
            if (userModel.role.equals(FieldConstants.ROLE_TYPES.EMPLOYER)) moveToJobPostActivity(this);
            else moveToJobSearchActivity(this);
        });
        findViewById(R.id.userPicture).setOnClickListener(v -> {
            // To be implemented in iteration 3.
        });
    }

    private void viewRecyclerPopulator(UserModel user) {
        // To be implemented in iteration 3.
        userRecycler.setVisibility(View.GONE);
        if (user.role.equals(FieldConstants.ROLE_TYPES.EMPLOYER)) {
            favUsersTitle.setText(FieldConstants.ROLE_TYPES.EMPLOYEE);
            statusLabel.setText("No favourite employees");
        } else {
            favUsersTitle.setText(FieldConstants.ROLE_TYPES.EMPLOYER);
            statusLabel.setText("No favourite employers");
        }
        statusLabel.setVisibility(View.VISIBLE);
    }

    private void toggleEditMode() {
        isEditing = !isEditing;

        if (nameField != null) nameField.setEnabled(isEditing);
        if (emailField != null) emailField.setEnabled(isEditing);
        if (phoneField != null) phoneField.setEnabled(isEditing);
        if (saveButton != null) saveButton.setEnabled(isEditing);
    }

    private void saveAccountInformation() {
        String newName = nameField != null ? nameField.getText().toString().trim() : "";
        String newEmail = emailField != null ? emailField.getText().toString().trim() : "";
        String newPhone = phoneField != null ? phoneField.getText().toString().trim() : "";

        if (newName.isEmpty() || newEmail.isEmpty() || newPhone.isEmpty()) {
            Toast.makeText(this, "All fields must be filled.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (userModel != null) {
            userModel.name = newName;
            userModel.email = newEmail;
            userModel.phoneNumber = newPhone;
        }

        try {
            userController.updateAccountInformation();
            Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
            accountName.setText(newName);
            toggleEditMode();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to update profile: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showEmployeeFavorites(UserModel user) {
        favoriteJobCategories.setVisibility(View.VISIBLE);
        viewRecyclerPopulator(user);
    }

    private void showEmployerFavorites(UserModel user) {
        favoriteJobCategories.setVisibility(View.GONE);
        viewRecyclerPopulator(user);
    }

    private void setupRoleBasedUI(UserModel user) {
        if (user.role.equals(FieldConstants.ROLE_TYPES.EMPLOYER)) {
            postingsButton.setImageResource(R.drawable.create_post_button);
            showEmployerFavorites(user);
        } else showEmployeeFavorites(user);
    }
}