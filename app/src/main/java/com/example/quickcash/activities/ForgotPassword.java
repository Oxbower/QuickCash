package com.example.quickcash.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.example.quickcash.RunApp;
import com.example.quickcash.R;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.validation.LoginValidation;

public class ForgotPassword extends RunApp implements View.OnClickListener{

    private TextView statusMsg;
    private EditText emailField;
    private Button resetButton;

    public UserController controller;
    public LoginValidation validator;

    private void initializeUI() {
        statusMsg = findViewById(R.id.statusLabel);
        emailField = findViewById(R.id.userEmail);
        resetButton = findViewById(R.id.resetBtn);
    }

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.forgot_password);
        setViewCompat(this);

        validator = new LoginValidation();

        if (this.controller == null) {
            this.controller = new UserController(authManager);
        }

        initializeUI();

        resetButton.setOnClickListener(this);
    }

    public void dependencyInjection(UserController controller) {
        this.controller = controller;
    }

    @Override
    public void onClick(View view) {
        if (this.controller.callback == null) {
            FirebaseCallback<Object> firebaseResponse = new FirebaseCallback<>() {
                @Override
                public void onSuccess(Object data) {
                    statusMsg.setText("Reset link has been sent to your email");
                }

                @Override
                public void onError(Exception e) {
                    statusMsg.setText(EnvironmentConstants.FAILED_RESET_PASSWORD);
                }
            };

            this.controller.setCallback(firebaseResponse);
        }

        String email = emailField.getText().toString().trim();
        if (!validator.isValidEmail(email)) {
            setStatusMessage(EnvironmentConstants.INVALID_EMAIL);
        } else {
                FirebaseCallback<Object> firebaseResponse = new FirebaseCallback<>() {

                    @Override
                    public void onSuccess(Object data) {
                        statusMsg.setText("Reset link has been sent to your email");
                    }

                    @Override
                    public void onError(Exception e) {
                        statusMsg.setText(EnvironmentConstants.FAILED_RESET_PASSWORD);
                    }
                };
                controller.setCallback(firebaseResponse);
                controller.createNewPasswordReset(email);
        }
    }
}
