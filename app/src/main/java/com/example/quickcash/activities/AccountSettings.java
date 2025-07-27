package com.example.quickcash.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.webkit.CookieManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.lib.Logger;
import com.paypal.android.sdk.payments.PayPalPayment;
import com.paypal.android.sdk.payments.PayPalService;
import com.paypal.android.sdk.payments.PaymentActivity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class AccountSettings extends RunApp {
    private UserController userController;
    private UserModel userModel;

    private LinearLayout favoriteJobCategories;
    private LinearLayout favoriteUsers;

    private TextView statusLabel;
    private TextView accountName;
    private TextView userRating;
    private TextView favUsersTitle;
    private EditText nameField;
    private EditText emailField;
    private Button editButton;
    private Button resetPasswordButton;
    private Button addPayPalButton;
    private ImageButton logoutButton;
    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;
    private RecyclerView userRecycler;

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.account_settings);
        setViewCompat(this);

        this.initializeUI();

        boolean isDebug = getIntent().getBooleanExtra(EnvironmentConstants.DEBUG_TAG, true) && EnvironmentSettings.DEBUG;

        if (!isDebug) {
            userModel = this.authManager.getUserModel();
            this.setupListeners();
            this.dependencyInjection();

            accountName.setText(userModel.name);
            userRating.setText(userModel.getPercentPositive());
            nameField.setText(userModel.name);
            emailField.setText(userModel.email);
        }
    }

    private void dependencyInjection() {
        // Used when regularly running app.
        this.userController = new UserController(this.authManager);
        setupRoleBasedUI(this.userModel);
        togglePaypalButton();
    }

    public void dependencyInjection(AuthManager authManager, UserController controller, UserModel user) {
        // Used when testing with mocks.
        this.userController = controller;
        this.authManager = authManager;
        this.userModel = user;

        setupRoleBasedUI(this.userModel);
        setupListeners();
        togglePaypalButton();
        accountName.setText(userModel.name);
        userRating.setText(userModel.getPercentPositive());
        nameField.setText(userModel.name);
        emailField.setText(userModel.email);
    }

    private void initializeUI() {
        userRating = findViewById(R.id.userRating);
        favoriteJobCategories = findViewById(R.id.favoriteJobTypes);
        favoriteUsers = findViewById(R.id.favoriteUsers);
        statusLabel = findViewById(R.id.statusLabel);
        accountName = findViewById(R.id.accountName);
        favUsersTitle = findViewById(R.id.favouriteUsersTitle);
        nameField = findViewById(R.id.nameField);
        emailField = findViewById(R.id.emailField);
        editButton = findViewById(R.id.editButton);
        resetPasswordButton = findViewById(R.id.resetPasswordButton);
        addPayPalButton = findViewById(R.id.addPayPalButton);
        logoutButton = findViewById(R.id.logoutButton);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
        userRecycler = findViewById(R.id.usersRecyclerView);
    }

    private void setupListeners() {
        editButton.setOnClickListener(v -> toggleEditMode());

        resetPasswordButton.setOnClickListener(v -> {
            // To be implemented in iteration 3.
        });

        addPayPalButton.setOnClickListener(v -> validatePaypalConn());

        logoutButton.setOnClickListener(v -> {
            userController.logout();
            moveToLoginActivity(this);
        });

        homeButton.setOnClickListener(v -> moveToDashboardActivity(this));
        profileButton.setOnClickListener(v -> moveToAccountSettingsActivity(this));

        postingsButton.setOnClickListener(v -> {
            if (userModel.paypalLinked) {
                if (userModel.role.equals(FieldConstants.ROLE_TYPES.EMPLOYER))
                    moveToJobPostActivity(this);
                else moveToJobSearchActivity(this);
            } else {
                Toast.makeText(this, "Paypal not linked!", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.userPicture).setOnClickListener(v -> {
            // To be implemented in iteration 3.
        });
    }

    private void viewRecyclerPopulator(UserModel user) {
        // To be implemented in iteration 3.
        userRecycler.setVisibility(View.GONE);
        if (user.role.equals(FieldConstants.ROLE_TYPES.EMPLOYER)) {
            favUsersTitle.setText(FieldConstants.ROLE_TYPES.EMPLOYEE);
            statusLabel.setText("No favourite employees");
        } else {
            favUsersTitle.setText(FieldConstants.ROLE_TYPES.EMPLOYER);
            statusLabel.setText("No favourite employers");
        }

        statusLabel.setVisibility(View.VISIBLE);
    }

    private void toggleEditMode() {
        // To be implemented in iteration 3.
    }

    private void togglePaypalButton() {
        if (userModel.paypalLinked) {
            addPayPalButton.setText(EnvironmentConstants.PAYPAL_LINKED);
            addPayPalButton.setEnabled(false);
            addPayPalButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.company_mint));
        }
    }

    private void showEmployeeFavorites(UserModel user) {
        favoriteJobCategories.setVisibility(View.VISIBLE);
        viewRecyclerPopulator(user);
    }

    private void showEmployerFavorites(UserModel user) {
        favoriteJobCategories.setVisibility(View.GONE);
        viewRecyclerPopulator(user);
    }

    private void setupRoleBasedUI(UserModel user) {
        if (user.role.equals(FieldConstants.ROLE_TYPES.EMPLOYER)) {
            postingsButton.setImageResource(R.drawable.create_post_button);
            showEmployerFavorites(user);
        } else showEmployeeFavorites(user);
    }

    protected void validatePaypalConn() {
        FirebaseCallback<UserModel> response = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<UserModel> response) {
                togglePaypalButton();
            }

            @Override
            public void onError(Response<UserModel> response) {
            }
        };

        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(authManager.getUID());
        userModel.linkPaypal(response, nestedDoc);
    }
}
