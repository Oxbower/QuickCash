package com.example.quickcash.activities;

import android.content.Context;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.lib.Logger;
import com.example.quickcash.utils.validation.UserValidation;

import java.util.List;

public class AccountCreation extends RunApp {
    private Context viewContext;
    private UserController controller;
    private UserValidation validator;

    private Spinner roleSelect;
    private Button createAccountButton;
    private Button loginButton;
    private EditText emailText;
    private EditText nameText;
    private EditText passwordText;
    private EditText phoneText;

    private String message;
    private String email;
    private String password;
    private String phone;
    private String name;
    private String role;

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.account_creation);
        setViewCompat(this);

        viewContext = AccountCreation.this;
        this.initializeUI();
        this.setupListeners();
        this.message = "";

        boolean isDebug = getIntent().getBooleanExtra(EnvironmentConstants.DEBUG_TAG, true) && EnvironmentSettings.DEBUG;

        if (!isDebug) {
            Logger.debug(EnvironmentConstants.ESPRESSO_TAG, "Debugger is off");
            this.dependencyInjection();
        }
    }

    private void dependencyInjection() {
        // Used when regularly running app.
        this.controller = new UserController(this.authManager);
        this.validator = new UserValidation();
    }

    public void dependencyInjection(AuthManager authManager, UserController controller) {
        // Used when testing with mocks.
        this.authManager = authManager;
        this.validator = new UserValidation();
        this.controller = controller;
    }

    private void initializeUI() {
        List<String> roles = FieldConstants.ROLE_TYPES.ROLE_TYPES_LIST;
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        roleSelect = findViewById(R.id.userRole);
        roleSelect.setAdapter(adapter);
        roleSelect.setSelection(0);
        createAccountButton = findViewById(R.id.submitButton);
        loginButton = findViewById(R.id.loginButton);
        emailText = findViewById(R.id.userEmail);
        nameText = findViewById(R.id.userName);
        passwordText = findViewById(R.id.userPassword);
        phoneText = findViewById(R.id.userPhone);
    }

    private void setupListeners() {
        loginButton.setOnClickListener(v -> this.moveToLoginActivity(viewContext));
        createAccountButton.setOnClickListener(v -> {if (validateInput()) onClick();});
    }

    private boolean validateInput() {
        message = "";
        email = emailText.getText().toString().trim();
        password = passwordText.getText().toString().trim();
        phone = phoneText.getText().toString().trim();
        name = nameText.getText().toString().trim();
        role = roleSelect.getSelectedItem().toString().trim();

        if (!validator.validateName(name)) message += EnvironmentConstants.INVALID_NAME + "\n";
        if (!validator.validateEmail(email)) message += EnvironmentConstants.INVALID_EMAIL + "\n";
        if (!validator.validatePassword(password)) message += EnvironmentConstants.INVALID_PASSWORD + "\n";
        if (!validator.validatePhoneNumber(phone)) message += EnvironmentConstants.INVALID_NUMBER + "\n";
        if (!validator.validateRole(role)) message += EnvironmentConstants.INVALID_ROLE + "\n";

        setStatusMessage(message);
        return message.isEmpty();
    }

    public void onClick() {
        FirebaseCallback<UserModel> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<UserModel> response) {
                moveToLoginActivity(viewContext);
            }

            @Override
            public void onError(Response<UserModel> response) {
                Logger.error(EnvironmentConstants.FIREBASE_DATABASE_TAG, response.message);
                setStatusMessage(EnvironmentConstants.FAILED_ACCOUNT_CREATION);
            }
        };

        UserModel user = new UserModel();
        user.setUserModel(email, password, name, phone, role);
        this.controller.createNewUser(firebaseResponse, user);
    }
}
