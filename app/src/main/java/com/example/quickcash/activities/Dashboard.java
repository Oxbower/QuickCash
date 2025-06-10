package com.example.quickcash.activities;

import com.example.quickcash.RunApp;
import com.example.quickcash.R;
import com.example.quickcash.controllers.AccountCreationController;
import com.example.quickcash.utils.firebase.UserAccount;
import com.google.firebase.auth.FirebaseUser;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class Dashboard extends RunApp {

    Button logoutBtn;
    UserAccount AuthAccount = new UserAccount();
    AccountCreationController User = new AccountCreationController(AuthAccount);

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
