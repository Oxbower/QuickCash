package com.example.quickcash.activities;

import android.content.Context;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.Drawable;
import android.location.Address;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.NotificationsController;
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.models.NotificationModel;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.lib.Logger;
import com.example.quickcash.utils.services.LocationServices;
import com.example.quickcash.utils.validation.PostValidation;

import java.time.Month;
import java.util.ArrayList;
import java.util.List;

public class JobPost extends RunApp {
    private Context viewContext;
    private PostController controller;
    private NotificationsController notificationsController;
    private PostValidation validator;

    private EditText title;
    private EditText description;
    private EditText amount;
    private EditText day;
    private Spinner month;
    private EditText year;
    private AutoCompleteTextView location;
    private EditText duration;
    private Spinner durationUnit;
    private Spinner rate;
    private Spinner category;
    private Spinner urgency;
    private Button postButton;
    private ImageButton notificationButton;
    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;

    private String titleText;
    private String descriptionText;
    private String amountText;
    private String dateText;
    private String locationText;
    private String durationText;
    private String durationUnitText;
    private String rateText;
    private String categoryText;
    private String urgencyText;
    private String message;

    private ArrayAdapter<String> addressAdapter;
    private String addressChosen;
    private List<Address> addresses;
    private double addressLatitude;
    private double addressLongitude;

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.job_post);
        setViewCompat(this);
        initLocationServices(this);

        this.viewContext = JobPost.this;
        this.validator = new PostValidation();
        this.message = "";

        this.initializeUI();
        this.loadSpinners();

        boolean isDebug = getIntent().getBooleanExtra(EnvironmentConstants.DEBUG_TAG, true) && EnvironmentSettings.DEBUG;

        if (!isDebug) {
            Logger.debug(EnvironmentConstants.ESPRESSO_TAG, "Debugger is off");
            this.dependencyInjection();
            this.setupListeners();
        }
    }

    private void dependencyInjection() {
        // Used when regularly running app.
        this.controller = new PostController(this.authManager);
        this.notificationsController = new NotificationsController();
        this.loadNotifications();
        this.validator = new PostValidation();
        locationService.getCurrentUserLocation(new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<Location> resp) {}
            @Override
            public void onError(Response<Location> resp) {}
        });
    }

    public void dependencyInjection(PostController controller, NotificationsController notificationsController, LocationServices locationService, String locationTest) {
        // Used when testing with mocks.
        this.controller = controller;
        this.notificationsController = notificationsController;
        this.locationService = locationService;
        this.addressChosen = locationTest;
        this.location.setAdapter(null);
        this.setupListeners();
    }

    private void initializeUI() {
        title = findViewById(R.id.title);
        description = findViewById(R.id.description);
        rate = findViewById(R.id.rate);
        amount = findViewById(R.id.amount);
        day = findViewById(R.id.day);
        month = findViewById(R.id.month);
        year = findViewById(R.id.year);
        location = findViewById(R.id.location);
        duration = findViewById(R.id.duration);
        durationUnit = findViewById(R.id.durationUnit);
        category = findViewById(R.id.category);
        urgency = findViewById(R.id.urgency);
        postButton = findViewById(R.id.postButton);
        notificationButton = findViewById(R.id.notificationButton);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
    }

    private void loadSpinners() {
        this.loadDurationUnitSpinner();
        this.loadRateSpinner();
        this.loadMonthSpinner();
        this.loadCategorySpinner();
        this.loadUrgencySpinner();
        this.loadLocationAutoFill();
    }

    private void loadLocationAutoFill() {
        addressAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                new ArrayList<>()
        );
        location.setAdapter(addressAdapter);
    }

    private void loadMonthSpinner() {
        List<String> months = new ArrayList<>();

        for (Month month: Month.values()) {
            String monthName = month.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.getDefault());
            months.add(monthName);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, months);
        month.setAdapter(adapter);
    }

    public void loadDurationUnitSpinner() {
        List<String> units = FieldConstants.DURATION_UNITS.DURATION_UNITS_LIST;
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, units);
        durationUnit.setAdapter(adapter);
    }

    public void loadRateSpinner() {
        List<String> rates = FieldConstants.RATE_TYPES.RATE_TYPES_LIST;
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, rates);
        spinnerAdapter.setDropDownViewResource(androidx.appcompat.R.layout.support_simple_spinner_dropdown_item);
        rate.setAdapter(spinnerAdapter);
    }

    public void loadCategorySpinner() {
        List<String> categories = FieldConstants.JOB_CATEGORIES.JOB_CATEGORIES_LIST;
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, categories);
        spinnerAdapter.setDropDownViewResource(androidx.appcompat.R.layout.support_simple_spinner_dropdown_item);
        category.setAdapter(spinnerAdapter);
    }

    public void loadUrgencySpinner() {
        List<String> urgencies = FieldConstants.URGENCY_TYPES.URGENCY_TYPES_LIST;
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, urgencies);
        spinnerAdapter.setDropDownViewResource(androidx.appcompat.R.layout.support_simple_spinner_dropdown_item);
        urgency.setAdapter(spinnerAdapter);
    }

    private void loadNotifications() {
        FirebaseCallback<List<NotificationModel>> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<List<NotificationModel>> response) {
                List<NotificationModel> notifications = response.data;

                if (!notifications.isEmpty()) {
                    notificationButton.setImageResource(R.drawable.flashing_notifications_button);
                    Drawable drawable = notificationButton.getDrawable();
                    if (drawable instanceof AnimationDrawable) ((AnimationDrawable) drawable).start();
                }
            }

            @Override
            public void onError(Response<List<NotificationModel>> response) {}
        };

        notificationsController.getAllUnreadUserNotifications(authManager.getUID(), firebaseResponse);
    }

    private void setupListeners() {
        notificationButton.setOnClickListener(v -> moveToNotificationsActivity(viewContext));
        homeButton.setOnClickListener(v -> moveToDashboardActivity(viewContext));
        profileButton.setOnClickListener(v -> moveToAccountSettingsActivity(viewContext));
        postingsButton.setOnClickListener(v -> moveToJobPostActivity(viewContext));
        postButton.setOnClickListener(v -> {
            if (validateInput()) onClick();
        });

        location.addTextChangedListener(new TextWatcher() {
            private final Handler handler = new Handler(Looper.getMainLooper());
            private Runnable searchRunnable;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) handler.removeCallbacks(searchRunnable);

                location.setAdapter(addressAdapter);

                // Allows for search debouncing so we are not spamming the API.
                searchRunnable = () -> {
                    FirebaseCallback<List<Address>> callback = new FirebaseCallback<List<Address>>() {
                        @Override
                        public void onSuccess(Response<List<Address>> response) {
                            addresses = response.data;
                            List<String> parsedAddress = new ArrayList<>();

                            for (Address address : addresses) {
                                parsedAddress.add(address.getAddressLine(0));
                            }

                            // Switches back to UI thread to update our AutoText.
                            runOnUiThread(() -> {
                                addressAdapter.clear();
                                addressAdapter.addAll(parsedAddress);
                                addressAdapter.notifyDataSetChanged();

                                if (!parsedAddress.isEmpty()) location.showDropDown(); // Force dropdown to appear.
                            });
                        }

                        @Override
                        public void onError(Response<List<Address>> response) {}
                    };

                    locationService.searchAddress(s.toString(), callback);
                };

                handler.postDelayed(searchRunnable, 100);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Make sure that if an address was chosen and then modified it would not be allowed to go through.
        location.setOnItemClickListener((parent, view, position, id) -> {
            String selectedItem = (String) parent.getItemAtPosition(position);
            location.setAdapter(null);
            addressChosen = selectedItem;
            addressLatitude = addresses.get(position).getLatitude();
            addressLongitude = addresses.get(position).getLongitude();
        });
    }

    private boolean validateInput () {
        message = "";

        titleText = title.getText().toString().trim();
        descriptionText = description.getText().toString().trim();
        amountText = amount.getText().toString().trim();
        dateText = day.getText().toString().trim() + "-" + month.getSelectedItem().toString().trim() + "-" + year.getText().toString().trim();
        locationText = location.getText().toString().trim();
        durationText = duration.getText().toString().trim();
        durationUnitText = durationUnit.getSelectedItem().toString().trim();
        rateText = rate.getSelectedItem().toString().trim();
        categoryText = category.getSelectedItem().toString().trim();
        urgencyText = urgency.getSelectedItem().toString().trim();

        if (!validator.validateDate(dateText)) message += EnvironmentConstants.INVALID_DATE + "\n";
        if (validator.validatePositiveNumber(amountText)) message += EnvironmentConstants.INVALID_AMOUNT + "\n";
        if (validator.validatePositiveNumber(durationText)) message += EnvironmentConstants.INVALID_DURATION + "\n";
        if (titleText.trim().isEmpty()) message += EnvironmentConstants.INVALID_TITLE + "\n";
        if (descriptionText.trim().isEmpty()) message += EnvironmentConstants.INVALID_DESCRIPTION + "\n";
        if (urgencyText.equals(FieldConstants.URGENCY_TYPES.SELECT)) message += EnvironmentConstants.INVALID_URGENCY + "\n";
        if (categoryText.equals(FieldConstants.JOB_CATEGORIES.SELECT)) message += EnvironmentConstants.INVALID_CATEGORY + "\n";
        if (locationText.trim().isEmpty() || !locationText.equals(addressChosen)) message += EnvironmentConstants.INVALID_LOCATION + "\n";

        setStatusMessage(message);
        return message.isEmpty();
    }

    public void onClick() {
        FirebaseCallback<PostModel> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<PostModel> response) {
                moveToDashboardActivity(viewContext);
            }

            @Override
            public void onError(Response<PostModel> response) {
                setStatusMessage(EnvironmentConstants.FAILED_POSTING_JOB);
            }
        };

        PostModel post = new PostModel();
        post.setPostModel(
                titleText,
                locationText,
                durationText,
                durationUnitText,
                rateText,
                amountText,
                descriptionText,
                categoryText,
                dateText,
                urgencyText);

        post.setLongitude(addressLongitude);
        post.setLatitude(addressLatitude);
        this.controller.createNewPost(firebaseResponse, post);
    }
}
