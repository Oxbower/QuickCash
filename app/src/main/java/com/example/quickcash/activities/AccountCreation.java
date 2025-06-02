package com.example.quickcash.activities;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.AccountCreationController;

import android.os.Bundle;

public class AccountCreation extends RunApp {
    protected AccountCreationController controller;

    @Override
    protected void onCreate (Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.account_creation);
        setViewCompat(this);

        controller = new AccountCreationController(authAccount);

        controller.createNewUser(
                "markjeraldsantiago@gmail.com",
                "123456789",
                "Mark",
                "123456789",
                "Employer"
        );
    }
}
