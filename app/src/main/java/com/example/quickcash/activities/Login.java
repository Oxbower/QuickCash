package com.example.quickcash.activities;

import android.content.Intent;
import android.os.Bundle;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.utils.validation.LoginValidation;

public class Login extends RunApp {
    public UserController controller;
    public LoginValidation validator;

    @Override
    protected void onCreate (Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.login);
        setViewCompat(this);
        startActivity(new Intent(this, AccountCreation.class));
    }

    // Mockito dependency injector --> pass in the controller to be mocked.
    public void dependencyInjection (UserController controller) {
        this.controller = controller;
    }
}
