package com.example.quickcash.activities;

import com.example.quickcash.RunApp;
import com.example.quickcash.R;
import com.example.quickcash.controllers.UserController;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class Dashboard extends RunApp {
    Button logoutBtn;
    UserController userController;

    @Override
    protected void onCreate (Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.dashboard);
        setViewCompat(this);

        dependencyInjection();
        exitAccount();
    }

    public void dependencyInjection () {
        this.userController = new UserController(this.authAccount);
    }

    public void dependencyInjection (UserController userController) {
        this.userController = userController;
    }

    public void switchLoginActivity() {
        startActivity(new Intent(this, Login.class));
        finish();
    }

    private void exitAccount() {
        logoutBtn = findViewById(R.id.logoutBtn);
        logoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                userController.logout();
                switchLoginActivity();
            }
        });
    }
}
