package com.example.quickcash.activities;

import com.example.quickcash.RunApp;
import com.example.quickcash.R;
import com.example.quickcash.controllers.DashboardController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.firebase.UserAccount;
import com.example.quickcash.utils.validation.DashboardValidation;

import android.os.Bundle;

public class Dashboard extends RunApp {
    DashboardController controller;
    DashboardValidation validator;

    @Override
    protected void onCreate (Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.dashboard);
        setViewCompat(this);

        dependencyInjection();
    }

    public void dependencyInjection () {
        this.controller = new DashboardController();
        this.validator = new DashboardValidation();
    }

    public void dependencyInjection (UserAccount account, UserModel user, DashboardController controller) {
        this.authAccount = account;
        this.controller = controller;
    }

    public void dashboardSwitcher () {

    }

    public void onLoad() {

    }
}
