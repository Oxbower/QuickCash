package com.example.quickcash.activities;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;

import com.example.quickcash.controllers.AccountCreationController;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

public class AccountCreation extends RunApp {
    public AccountCreationController controller;

    @Override
    protected void onCreate (Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.account_creation);
        setViewCompat(this);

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
        String[] role_l ={"choose your role", "employer", "employee"};
        Spinner type = findViewById(R.id.userRole);
        Button create = findViewById(R.id.submitButton);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, role_l);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        type.setAdapter(adapter);
        type.setSelection(0);

        create.setOnClickListener(view-> {
            String email = emailText.getText().toString().trim();
            String password = passwordText.getText().toString().trim();
            String phone = phoneText.getText().toString().trim();
            String name = nameText.getText().toString().trim();
            String role = type.getSelectedItem().toString();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "please fill up the blank", Toast.LENGTH_SHORT).show();
                return;
            }

            if (name.contains(" ") || email.contains(" ") || password.contains(" ") || phone.contains(" ")) {
                Toast.makeText(this, "please do not enter any space", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")) {
                Toast.makeText(this, "please enter valid address", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 8) {
                Toast.makeText(this, "8 digits password at least", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!phone.matches("^\\d{10}$")) {
                Toast.makeText(this, "please enter valid phone number", Toast.LENGTH_SHORT).show();
                return;
            }

            if(type.getSelectedItemPosition() == 0){
                Toast.makeText(this,"please choose your role", Toast.LENGTH_SHORT).show();
                return;
            }

            this.controller.createNewUser(email,password,name,phone,role);
            Toast.makeText(this, "please check your email for verification",Toast.LENGTH_LONG).show();

            startActivity(new Intent(this, Login.class));
            finish();
        });
    }
}
