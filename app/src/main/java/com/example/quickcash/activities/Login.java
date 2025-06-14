package com.example.quickcash.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.validation.LoginValidation;

public class Login extends RunApp {
    private Context viewContext;
    private UserController controller;
    private LoginValidation validator;

    //UI
    private Spinner roleSelect;
    private EditText emailText;
    private EditText passwordText;
    private Button loginButton;
    private Button createAccountButton;
    private Button forgotPasswordButton;

    //String
    private String message;
    private String email;
    private String password;
    private String role;


    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.login);
        setViewCompat(this);

        viewContext = Login.this;

        this.initializeUI();
        this.setupListeners();

        this.message = "";

        boolean isDebug = getIntent().getBooleanExtra("DEBUG", true) && EnvironmentSettings.DEBUG;

        if (!isDebug) {
            this.dependencyInjection();
        }
    }

    public void dependencyInjection() {
        this.controller = new UserController(authManager);
        this.validator = new LoginValidation();
    }

    public void dependencyInjection(UserController controller) {
        this.validator = new LoginValidation();
        this.controller = controller;
    }

    private void initializeUI() {
        String[] roles ={"Select your role", "Employer", "Employee"};
        roleSelect = findViewById(R.id.loginRole);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSelect.setAdapter(adapter);
        roleSelect.setSelection(0);

        loginButton = findViewById(R.id.loginButton);
        emailText = findViewById(R.id.loginEmail);
        passwordText = findViewById(R.id.loginPassword);
        createAccountButton = findViewById(R.id.createAccountButton);
        forgotPasswordButton = findViewById(R.id.forgotPasswordButton);
    }

    private void setupListeners() {
        loginButton.setOnClickListener(v -> {
            if (validateInput()) onClick();
        });

        forgotPasswordButton.setOnClickListener(v -> {
            moveToForgotPassword(viewContext);
        });

        createAccountButton.setOnClickListener(v -> {
            moveToAccountCreation(viewContext);
        });
    }

    private boolean validateInput() {
        email = emailText.getText().toString().trim();
        password = passwordText.getText().toString().trim();
        role = roleSelect.getSelectedItem().toString().trim();
        boolean validationSuccess = true;

        if (!validator.isValidEmail(email) || !validator.isValidPassword(password) || !validator.isValidRole(role)) {
            setStatusMessage(EnvironmentConstants.INVALID_LOGIN);
            validationSuccess = false;
        }

        return validationSuccess;
    }

    public void onClick() {
        FirebaseCallback<UserModel> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<UserModel> response) {
                moveToDashboardActivity(viewContext);
            }

            @Override
            public void onError(Response<UserModel> response) {
                if (response.message.equals(ResponseTypes.FORBIDDEN)) {
                    setStatusMessage(EnvironmentConstants.UNVERIFIED);
                } else {
                    setStatusMessage(EnvironmentConstants.FAILED_AUTH);
                }
            }
        };

        this.controller.createNewLogin(firebaseResponse, email, password, role);
    }
}
