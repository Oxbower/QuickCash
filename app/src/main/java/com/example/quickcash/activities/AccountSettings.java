package com.example.quickcash.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.FavouriteController;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.FavouriteModel;
import com.example.quickcash.models.PreferenceModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.lib.GenericAdapter;
import com.example.quickcash.utils.lib.Logger;
import com.example.quickcash.utils.validation.UserValidation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import java.util.ArrayList;
import java.util.List;

public class AccountSettings extends RunApp {
    private UserController userController;
    private FavouriteController favouriteController;

    private UserModel userModel;
    private UserValidation validator;
    private PreferenceModel preferenceModel;

    private LinearLayout favoriteJobCategories;
    private LinearLayout totalIncomeContainer;
    private TextView statusLabel;
    private TextView accountName;
    private TextView userRating;
    private TextView incomeAmount;
    private TextView favUsersTitle;
    private EditText nameField;
    private EditText emailField;
    private EditText phoneField;
    private EditText radiusField;
    private Button editButton;
    private Button saveButton;
    private Button addPayPalButton;
    private ImageButton logoutButton;
    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;
    private RecyclerView userRecycler;
    private Button babysittingButton;
    private Button yardWorkButton;
    private Button manualLabourButton;
    private Button technologyButton;
    private Button tutoringButton;
    private Button cleaningButton;
    private Button otherButton;

    private List<String> selectedJobCategories = new ArrayList<>();
    private List<UserModel> favouriteUsersCollection = new ArrayList<>();

    private boolean isEditing = false;

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.account_settings);
        setViewCompat(this);

        validator = new UserValidation();
        this.initializeUI();
        nameField.setEnabled(false);
        emailField.setEnabled(false);
        phoneField.setEnabled(false);
        radiusField.setEnabled(false);

        boolean isDebug = getIntent().getBooleanExtra(EnvironmentConstants.DEBUG_TAG, true) && EnvironmentSettings.DEBUG;

        if (!isDebug) {
            userModel = this.authManager.getUserModel();
            preferenceModel = new PreferenceModel();

            favouriteController = new FavouriteController(authManager);

            this.setupListeners();
            this.dependencyInjection();

            accountName.setText(userModel.name);
            userRating.setText(userModel.getPercentPositive());
            if (userModel.role.equals(FieldConstants.ROLE_TYPES.EMPLOYEE)) {
                totalIncomeContainer.setVisibility(View.VISIBLE);
                incomeAmount.setText(String.format("$%.2f", userModel.totalIncome));
            }
            nameField.setText(userModel.name);
            emailField.setText(userModel.email);
            phoneField.setText(userModel.phoneNumber);
            radiusField.setText(String.format("%s", userModel.locationRadius));
        }
    }

    private void dependencyInjection() {
        // Used when regularly running app.
        this.userController = new UserController(this.authManager);
        setupRoleBasedUI(this.userModel);
        loadPreferencesFromFirebase();
        togglePaypalButton();
        this.onLoad();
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
        if (userModel.role.equals(FieldConstants.ROLE_TYPES.EMPLOYEE)) {
            totalIncomeContainer.setVisibility(View.VISIBLE);
            incomeAmount.setText(String.format("$%.2f", userModel.totalIncome));
        }
        nameField.setText(userModel.name);
        emailField.setText(userModel.email);
        phoneField.setText(userModel.phoneNumber);
        radiusField.setText(String.format("%s", userModel.locationRadius));
    }

    private void initializeUI() {
        userRating = findViewById(R.id.userRating);
        favoriteJobCategories = findViewById(R.id.favoriteJobTypes);
        statusLabel = findViewById(R.id.statusLabel);
        accountName = findViewById(R.id.accountName);
        incomeAmount = findViewById(R.id.incomeAmount);
        favUsersTitle = findViewById(R.id.favouriteUsersTitle);
        nameField = findViewById(R.id.nameField);
        emailField = findViewById(R.id.emailField);
        phoneField = findViewById(R.id.phoneField);
        radiusField = findViewById(R.id.radiusField);
        editButton = findViewById(R.id.editToggleButton);
        saveButton = findViewById(R.id.saveButton);
        addPayPalButton = findViewById(R.id.addPayPalButton);
        logoutButton = findViewById(R.id.logoutButton);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
        userRecycler = findViewById(R.id.usersRecyclerView);
        totalIncomeContainer = findViewById(R.id.totalIncomeContainer);
        babysittingButton = findViewById(R.id.babysittingButton);
        yardWorkButton = findViewById(R.id.yardWorkButton);
        manualLabourButton = findViewById(R.id.manualLabourButton);
        technologyButton = findViewById(R.id.technologyButton);
        tutoringButton = findViewById(R.id.tutoringButton);
        cleaningButton = findViewById(R.id.cleaningButton);
        otherButton = findViewById(R.id.otherButton);
    }

    private void setupListeners() {
        editButton.setOnClickListener(v -> toggleEditMode());
        saveButton.setOnClickListener(v -> saveAccountInformation());
        addPayPalButton.setOnClickListener(v -> validatePaypalConn());
        logoutButton.setOnClickListener(v -> {
            userController.logout();
            moveToLoginActivity(this);
        });
        homeButton.setOnClickListener(v -> moveToDashboardActivity(this));
        profileButton.setOnClickListener(v -> moveToAccountSettingsActivity(this));
        postingsButton.setOnClickListener(v -> {
            if (userModel.linkedPayPal) {
                if (userModel.role.equals(FieldConstants.ROLE_TYPES.EMPLOYER))
                    moveToJobPostActivity(this);
                else moveToJobSearchActivity(this);
            } else {
                Toast.makeText(this, EnvironmentConstants.PAYPAL_NOT_LINKED, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void viewRecyclerPopulator(RecyclerView recyclerView, TextView textView) {
        if (favouriteUsersCollection.isEmpty()) return;
        textView.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        GenericAdapter<UserModel> adapter = new GenericAdapter<>(
                favouriteUsersCollection,
                R.layout.favourite_user_fragment,
                (itemView, user, pos) -> {
                    TextView name = itemView.findViewById(R.id.accountName);
                    TextView rating = itemView.findViewById(R.id.userRating);

                    name.setText(user.name);
                    rating.setText(user.getPercentPositive());
                }
        );

        recyclerView.setAdapter(adapter);
    }

    private void toggleEditMode() {
        isEditing = !isEditing;
        nameField.setEnabled(isEditing);
        phoneField.setEnabled(isEditing);
        radiusField.setEnabled(isEditing);

        if (isEditing) {
            saveButton.setVisibility(View.VISIBLE);
            editButton.setVisibility(View.GONE);
        } else {
            saveButton.setVisibility(View.GONE);
            editButton.setVisibility(View.VISIBLE);
        }
    }

    private void saveAccountInformation() {
        FirebaseCallback<Void> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<Void> response) {
                toggleEditMode();
            }

            @Override
            public void onError(Response<Void> response) {}
        };

        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(authManager.getUID());

        String newName = nameField.getText().toString().trim();
        String newPhone = phoneField.getText().toString().trim();
        int newRadius = Integer.parseInt(radiusField.getText().toString().trim());

        if (!validator.validateName(newName)) newName = userModel.name;
        if (!validator.validatePhoneNumber(newPhone)) newPhone = userModel.phoneNumber;
        if (!validator.validateRadius(newRadius)) newRadius = userModel.locationRadius;

        Map<String, Object> fieldsToUpdate = new HashMap<>();
        fieldsToUpdate.put(FieldConstants.UserModelAttributes.NAME, newName);
        fieldsToUpdate.put(FieldConstants.UserModelAttributes.PHONE_NUMBER, newPhone);
        fieldsToUpdate.put(FieldConstants.UserModelAttributes.RADIUS, newRadius);

        accountName.setText(newName);
        nameField.setText(newName);
        phoneField.setText(newPhone);
        radiusField.setText(String.format("%s", newRadius));
        userModel.updateUserInformation(firebaseResponse, nestedDoc, fieldsToUpdate);
    }

    private void togglePaypalButton() {
        if (userModel.linkedPayPal) {
            addPayPalButton.setText(EnvironmentConstants.PAYPAL_LINKED);
            addPayPalButton.setEnabled(false);
            addPayPalButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.company_mint));
        }
    }

    private void showEmployeeFavorites() {
        favoriteJobCategories.setVisibility(View.VISIBLE);
        favUsersTitle.setText(FieldConstants.ROLE_TYPES.EMPLOYER);
        statusLabel.setText(EnvironmentConstants.NO_FAV_EMPLOYERS);

        setupJobCategoryToggle(babysittingButton, FieldConstants.JOB_CATEGORIES.BABYSITTING);
        setupJobCategoryToggle(yardWorkButton, FieldConstants.JOB_CATEGORIES.YARD_WORK);
        setupJobCategoryToggle(manualLabourButton, FieldConstants.JOB_CATEGORIES.MANUAL_LABOUR);
        setupJobCategoryToggle(technologyButton, FieldConstants.JOB_CATEGORIES.TECHNOLOGY);
        setupJobCategoryToggle(tutoringButton, FieldConstants.JOB_CATEGORIES.TUTORING);
        setupJobCategoryToggle(cleaningButton, FieldConstants.JOB_CATEGORIES.CLEANING);
        setupJobCategoryToggle(otherButton, FieldConstants.JOB_CATEGORIES.OTHER);
    }

    private void showEmployerFavorites() {
        favoriteJobCategories.setVisibility(View.GONE);
        favUsersTitle.setText(FieldConstants.ROLE_TYPES.EMPLOYEE);
        statusLabel.setText(EnvironmentConstants.NO_FAV_EMPLOYEES);
    }

    private void setupRoleBasedUI(UserModel user) {
        if (user.role.equals(FieldConstants.ROLE_TYPES.EMPLOYER)) {
            postingsButton.setImageResource(R.drawable.create_post_button);
            showEmployerFavorites();
        } else showEmployeeFavorites();
    }

    protected void validatePaypalConn() {
        FirebaseCallback<UserModel> response = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<UserModel> response) {
                togglePaypalButton();
            }

            @Override
            public void onError(Response<UserModel> response) {}
        };

        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(authManager.getUID());
        userModel.linkPayPal(response, nestedDoc);
    }

    private void setupJobCategoryToggle(Button button, String jobCategory) {
        setToggleState(button, jobCategory);

        button.setOnClickListener(v -> {
            boolean isSelected = !button.isSelected();
            button.setSelected(isSelected);

            if(isSelected) {
                selectedJobCategories.add(jobCategory);
            } else {
                selectedJobCategories.remove(jobCategory);
            }

            setToggleState(button, jobCategory);

            preferenceModel.savePreferencesToFirebase(authManager, selectedJobCategories, new FirebaseCallback<PreferenceModel>() {
                @Override
                public void onSuccess(Response<PreferenceModel> response) {}

                @Override
                public void onError(Response<PreferenceModel> response) {}
            });
        });
    }

    private void loadPreferencesFromFirebase() {
        preferenceModel.getPreferencesFromFirebase(authManager, new FirebaseCallback<PreferenceModel>() {
            @Override
            public void onSuccess(Response<PreferenceModel> response) {
                PreferenceModel data = response.data;
                if (data != null && data.preferredCategories != null) {
                    selectedJobCategories.clear();
                    selectedJobCategories.addAll(data.preferredCategories);
                    updateToggleButtonStates();
                }
            }

            @Override
            public void onError(Response<PreferenceModel> response) {}
        });
    }

    private void updateToggleButtonStates() {
        setToggleState(babysittingButton, FieldConstants.JOB_CATEGORIES.BABYSITTING);
        setToggleState(yardWorkButton, FieldConstants.JOB_CATEGORIES.YARD_WORK);
        setToggleState(manualLabourButton, FieldConstants.JOB_CATEGORIES.MANUAL_LABOUR);
        setToggleState(technologyButton, FieldConstants.JOB_CATEGORIES.TECHNOLOGY);
        setToggleState(tutoringButton, FieldConstants.JOB_CATEGORIES.TUTORING);
        setToggleState(cleaningButton, FieldConstants.JOB_CATEGORIES.CLEANING);
        setToggleState(otherButton, FieldConstants.JOB_CATEGORIES.OTHER);
    }

    private void setToggleState(Button button, String jobCategory) {
        if (selectedJobCategories.contains(jobCategory)) {
            button.setSelected(true);
            button.setBackgroundColor(getResources().getColor(R.color.company_periwinkle, null));
        } else {
            button.setSelected(false);
            button.setBackgroundColor(getResources().getColor(R.color.company_slate, null));
        }
    }

    private void onLoad() {
        FirebaseCallback<FavouriteModel> firebaseCallback = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<FavouriteModel> response) {
                FavouriteModel favouriteModel = response.data;
                final int[] remainingItems = {favouriteModel.favouriteUsers.size()};

                //read all the userModels with the same Id's
                for (String id : favouriteModel.favouriteUsers) {
                    //this is a stupid check but it is a necessity
                    if (id == null) {
                        remainingItems[0] -= 1;
                        continue;
                    }
                    String trimmedId = id.replace("\"", "").trim();
                    if ("1".equals(trimmedId)) {
                        remainingItems[0] -= 1;
                        continue;
                    }

                    List<String> nestedDoc = new ArrayList<>();
                    nestedDoc.add(id);

                    FirebaseCallback<UserModel> userModelCallback = new FirebaseCallback<>() {
                        @Override
                        public void onSuccess(Response<UserModel> response) {
                            UserModel favouriteUser = response.data;
                            favouriteUsersCollection.add(favouriteUser);
                            remainingItems[0] -= 1;

                            if (remainingItems[0] <= 0)
                                viewRecyclerPopulator(userRecycler, statusLabel);
                        }

                        @Override
                        public void onError(Response<UserModel> response) {
                            remainingItems[0] -= 1;
                        }
                    };

                    userModel.readDocument(userModelCallback, nestedDoc, UserModel.class);
                }
            }

            @Override
            public void onError(Response<FavouriteModel> response) {}
        };

        favouriteController.getFavourites(firebaseCallback, authManager.getUID());
    }
}
