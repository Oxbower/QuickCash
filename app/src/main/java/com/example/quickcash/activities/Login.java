package com.example.quickcash.activities;

import android.os.Bundle;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;

public class Login extends RunApp {
    @Override
    protected void onCreate (Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.login);
        setViewCompat(this);
    }
}
