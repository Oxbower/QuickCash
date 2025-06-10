package com.example.quickcash.activities;

import com.example.quickcash.RunApp;
import com.example.quickcash.R;
import com.example.quickcash.controllers.AccountCreationController;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class Dashboard extends RunApp {

    Button logoutBtn;
    AccountCreationController User;

    @Override
    protected void onCreate (Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.dashboard);
        setViewCompat(this);
        exitAccount();
    }

    private void exitAccount() {
        logoutBtn = findViewById(R.id.logoutBtn);
        logoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                User.logout();
                startActivity(new Intent(Dashboard.this, Login.class));
                finish();
            }
        });
    }
}
