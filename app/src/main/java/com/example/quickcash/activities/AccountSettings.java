package com.example.quickcash.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.DashboardController;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;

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
    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;

    private boolean isEditing = false;

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.account_settings);
        setViewCompat(this);

        viewContext = AccountSettings.this;
        this.initializeUI();
        this.setupListeners();
        this.dependencyInjection();
        this.onLoad();
    }

    private void initializeUI() {
        accountName = findViewById(R.id.accountName);
        nameField = findViewById(R.id.nameField);
        emailField = findViewById(R.id.emailField);
        editButton = findViewById(R.id.editButton);
        changePasswordButton = findViewById(R.id.changePasswordButton);
        addPayPalButton = findViewById(R.id.addPayPalButton);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
    }

    private void setupListeners() {
        editButton.setOnClickListener(v -> toggleEditMode());

        changePasswordButton.setOnClickListener(v -> {
            Toast.makeText(this, "Change Password clicked", Toast.LENGTH_SHORT).show();
        });

        addPayPalButton.setOnClickListener(v -> {
            Toast.makeText(this, "Add PayPal Account clicked", Toast.LENGTH_SHORT).show();
        });

        homeButton.setOnClickListener(v -> {
            moveToDashboardActivity(viewContext);
        });

        profileButton.setOnClickListener(v -> {
            Toast.makeText(this, "Profile clicked", Toast.LENGTH_SHORT).show();
        });

        postingsButton.setOnClickListener(v -> {
            Toast.makeText(this, "Postings clicked", Toast.LENGTH_SHORT).show();
        });
    }

    private void dependencyInjection() {
        this.controller = new DashboardController(this.authManager);
        this.userController = new UserController(this.authManager);
    }

    private void toggleEditMode() {
        isEditing = !isEditing;
        nameField.setEnabled(isEditing);
        emailField.setEnabled(isEditing);
        editButton.setText(isEditing ? "Save" : "Edit");

        if (!isEditing) {
            Toast.makeText(this, "Changes saved", Toast.LENGTH_SHORT).show();
        }
    }

    public void onLoad() {
        FirebaseCallback<UserModel> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<UserModel> response) {
                UserModel user = response.data;
                controller.setCurrentUser(user);

                if (accountName != null) accountName.setText(user.name);
                if (nameField != null) nameField.setText(user.name);
                if (emailField != null) emailField.setText(user.email);
            }

            @Override
            public void onError(Response<UserModel> response) {
                Toast.makeText(viewContext, "Error loading user data", Toast.LENGTH_SHORT).show();
            }
        };

        controller.getUser(firebaseResponse);
    }
}