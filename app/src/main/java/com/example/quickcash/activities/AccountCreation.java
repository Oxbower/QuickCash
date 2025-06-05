package com.example.quickcash.activities;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;

import com.example.quickcash.controllers.AccountCreationController;
import com.example.quickcash.utils.validation.AccountCreationValidation;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

public class AccountCreation extends RunApp {
    public AccountCreationController controller;
    public AccountCreationValidation validation;

    @Override
    protected void onCreate (Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.account_creation);
        setViewCompat(this);

        validation = new AccountCreationValidation();

        //need for mocking to work properly!
        if (this.controller == null) {
            this.controller = new AccountCreationController(authAccount);
        }

        pageSetup();
    }

    protected void pageSetup() {
        EditText emailText = findViewById(R.id.userEmail);
        EditText nameText = findViewById(R.id.userName);
        EditText passwordText= findViewById(R.id.userPassword);
        EditText phoneText = findViewById(R.id.userPhone);
        String[] role_l ={"Select your role", "Employer", "Employee"};
        Spinner type = findViewById(R.id.userRole);
        Button create = findViewById(R.id.submitButton);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, role_l);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        type.setAdapter(adapter);
        type.setSelection(0);

        create.setOnClickListener(view -> {
            String email = emailText.getText().toString().trim();
            String password = passwordText.getText().toString().trim();
            String phone = phoneText.getText().toString().trim();
            String name = nameText.getText().toString().trim();
            String role = type.getSelectedItem().toString();

            if (!validation.validateName(name)) {
                Toast.makeText(this, "Please put in your name", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!validation.validateEmail(email)) {
                Toast.makeText(this, "Please put in a valid email", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!validation.validatePassword(password)) {
                Toast.makeText(this, "Please make sure you password is 8 characters long and have a mix of other characters", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!validation.validatePhoneNumber(phone)) {
                Toast.makeText(this, "Not a valid phone number", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!validation.validateRole(role)) {
                Toast.makeText(this, "Not a valid role", Toast.LENGTH_SHORT).show();
                return;
            }

            if (this.controller.createNewUser(email, password, name, phone, role) != null) {
                Toast.makeText(this, "Please verify your email",Toast.LENGTH_LONG).show();
                startActivity(new Intent(this, Login.class));
                finish();
            } else {
                Toast.makeText(this, "Failed creating user",Toast.LENGTH_LONG).show();
            }
        });
    }
}
