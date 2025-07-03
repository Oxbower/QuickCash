package com.example.quickcash.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.lib.Logger;
import com.example.quickcash.utils.validation.LoginValidation;

public class ForgotPassword extends RunApp {
    private UserController controller;
    private LoginValidation validator;

    private TextView statusMsg;
    private EditText emailField;
    private Button resetButton;
    private Button loginButton;

    private String message;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.forgot_password);
        setViewCompat(this);

        this.initializeUI();
        this.setupListeners();
        this.message = "";

        boolean isDebug = getIntent().getBooleanExtra("DEBUG", true) && EnvironmentSettings.DEBUG;

        if (!isDebug) {
            Logger.debug(EnvironmentConstants.ESPRESSO_TAG, "Debugger is off");
            this.dependencyInjection();
        }
    }

    public void dependencyInjection() {
        this.validator = new LoginValidation();
        this.controller = new UserController(authManager);
    }

    public void dependencyInjection(UserController controller) {
        validator = new LoginValidation();
        this.controller = controller;
    }

    private void initializeUI() {
        statusMsg = findViewById(R.id.statusLabel);
        emailField = findViewById(R.id.userEmail);
        resetButton = findViewById(R.id.resetButton);
        loginButton = findViewById(R.id.loginButton);
    }

    private void setupListeners() {
        resetButton.setOnClickListener(v -> {
            if (validateInput()) onClick();
        });

        loginButton.setOnClickListener(v -> {
            moveToLoginActivity(this);
        });
    }

    private boolean validateInput() {
        email = emailField.getText().toString().trim();
        boolean validationSuccess = true;

        if (!validator.isValidEmail(email)) {
            setStatusMessage(EnvironmentConstants.INVALID_EMAIL);
            validationSuccess = false;
        }

        return validationSuccess;
    }

    public void onClick() {
        FirebaseCallback<UserModel> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<UserModel> response) {
                statusMsg.setText(EnvironmentConstants.SUCCESSFUL_RESET_PASSWORD);
            }

            @Override
            public void onError(Response<UserModel> response) {
                statusMsg.setText(EnvironmentConstants.FAILED_RESET_PASSWORD);
            }
        };

        controller.createNewPasswordReset(firebaseResponse, email);
    }
}
