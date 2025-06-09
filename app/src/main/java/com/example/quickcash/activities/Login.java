package com.example.quickcash.activities;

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
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.EnvironmentConstants;
import com.example.quickcash.utils.validation.LoginValidation;

public class Login extends RunApp implements View.OnClickListener {
    public UserController controller;
    public LoginValidation validator;

    @Override
    protected void onCreate (Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.login);
        setViewCompat(this);
        startActivity(new Intent(this, AccountCreation.class));
        validator = new LoginValidation();

        // Need for mocking to work properly!
        if (this.controller == null) {
            this.controller = new UserController(authAccount);
        }

        this.loadRoleSpinner();
        this.loadLoginButton();
    }

    // Mockito dependency injector --> pass in the controller to be mocked.
    public void dependencyInjection (UserController controller) {
        this.controller = controller;
    }

    protected void loadRoleSpinner () {
        String[] roles ={"Select your role", "Employer", "Employee"};
        Spinner type = findViewById(R.id.loginUserRole);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        type.setAdapter(adapter);
        type.setSelection(0);
    }

    protected void loadLoginButton () {
        Button create = findViewById(R.id.loginButton);
        create.setOnClickListener(this::onClick);
    }

    protected String getEmailText () {
        EditText emailText = findViewById(R.id.loginUserEmail);
        return emailText.getText().toString().trim();
    }

    protected String getPasswordText () {
        EditText passwordText = findViewById(R.id.loginUserPassword);
        return passwordText.getText().toString().trim();
    }

    protected String getRoleText () {
        Spinner roleText = findViewById(R.id.loginUserRole);
        return roleText.getSelectedItem().toString().trim();
    }

    protected void failedAuth () {
        String status = "Failed to login user.";
        setStatusMessage(status);
    }

    protected void moveToDashboardActivity () {
        startActivity(new Intent(this, Dashboard.class));
        finish();
    }

    @Override
    public void onClick(View view) {
        String message = "";

        if (this.controller.callback == null) {
            FirebaseCallback<Object> firebaseResponse = new FirebaseCallback<Object>() {
                @Override
                public void onSuccess(Object data) {
                    moveToDashboardActivity();
                }

                @Override
                public void onError(Exception e) {
                    failedAuth();
                }
            };

            this.controller.setCallback(firebaseResponse);
        }

        String email = getEmailText();
        String password = getPasswordText();
        String role = getRoleText();

        if (!validator.isValidEmail(email) || !validator.isValidPassword(password) || !validator.isValidRole(role)) {
            message = EnvironmentConstants.INVALID_LOGIN;
        }

        else {
            // Buggy?
            controller.createNewLogin(email, password, role);
        }

        setStatusMessage(message);
    }
}
