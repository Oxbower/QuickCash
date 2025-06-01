package com.example.quickcash.activities;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;

import android.os.Bundle;

public class AccountCreation extends RunApp {
    @Override
    protected void onCreate (Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.account_creation);
        setViewCompat(this);
    }
}
