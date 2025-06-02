package com.example.quickcash.activities;

import com.example.quickcash.RunApp;
import com.example.quickcash.R;

import android.content.Intent;
import android.os.Bundle;

public class Login extends RunApp {
    @Override
    protected void onCreate (Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.login);
        setViewCompat(this);

        startActivity(new Intent(this, AccountCreation.class));
    }
}
