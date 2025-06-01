package com.example.quickcash.activities;

import com.example.quickcash.RunApp;
import com.example.quickcash.R;

import android.os.Bundle;

public class Dashboard extends RunApp {
    @Override
    protected void onCreate (Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.dashboard);
        setViewCompat(this);
    }
}
