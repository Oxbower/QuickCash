package com.example.quickcash.activities;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.AccountCreationController;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.EnvironmentConstants;
import com.example.quickcash.utils.validation.userValidation;
import com.google.firebase.database.DatabaseError;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

public class AccountCreation extends RunApp implements View.OnClickListener{
    public AccountCreationController controller;
    public userValidation validation;

    @Override
    protected void onCreate (Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.account_creation);
        setViewCompat(this);

        validation = new userValidation();

        //need for mocking to work properly!
        if (this.controller == null) {
            this.controller = new AccountCreationController(authAccount);
        }

        this.loadRoleSpinner();
        this.loadRegistrationButton();
    }

    /**
     * mockito dependency injector, pass in the controllers to be mocked
     * */
    public void dependencyInjection (AccountCreationController controller) {
        this.controller = controller;
    }

    protected void loadRoleSpinner () {
        String[] roles ={"Select your role", "Employer", "Employee"};
        Spinner type = findViewById(R.id.userRole);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        type.setAdapter(adapter);
        type.setSelection(0);
    }

    protected void loadRegistrationButton () {
        Button create = findViewById(R.id.submitButton);
        create.setOnClickListener(this);
    }

    protected String getEmailText () {
        EditText emailText = findViewById(R.id.userEmail);
        return emailText.getText().toString().trim();
    }

    protected String getNameText () {
        EditText nameText = findViewById(R.id.userName);
        return nameText.getText().toString().trim();
    }

    protected String getPasswordText () {
        EditText passwordText = findViewById(R.id.userPassword);
        return passwordText.getText().toString().trim();
    }

    protected String getPhoneText () {
        EditText phoneText = findViewById(R.id.userPhone);
        return phoneText.getText().toString().trim();
    }

    protected String getRoleText () {
        Spinner roleText = findViewById(R.id.userRole);
        return roleText.getSelectedItem().toString().trim();
    }

    protected void moveToLoginActivity () {
        Toast.makeText(this, "Please verify your email",Toast.LENGTH_LONG).show();
        startActivity(new Intent(this, Login.class));
        finish();
    }

    protected void failedAuth () {
        String status = "Failed creating a new user account";
        setStatusMessage(status);
    }

    @Override
    public void onClick(View view) {
        String message = "";

        if (this.controller.callback == null) {
            FirebaseCallback<Object> firebaseResponse = new FirebaseCallback<Object>() {
                @Override
                public void onSuccess(Object data) {
                    moveToLoginActivity();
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
        String phone = getPhoneText();
        String name = getNameText();
        String role = getRoleText();

        if (!validation.validateName(name)) {
            message += EnvironmentConstants.INVALID_NAME + "\n";
        }
        if (!validation.validateEmail(email)) {
            message += EnvironmentConstants.INVALID_EMAIL + "\n";
        }
        if (!validation.validatePassword(password)) {
            message += EnvironmentConstants.INVALID_PASSWORD + "\n";
        }
        if (!validation.validatePhoneNumber(phone)) {
            message += EnvironmentConstants.INVALID_NUMBER + "\n";
        }
        if (!validation.validateRole(role)) {
            message += EnvironmentConstants.INVALID_ROLE + "\n";
        }

        if (message.isEmpty()) this.controller.createNewUser(email, password, name, phone, role);
        setStatusMessage(message);
    }
}
