package com.example.quickcash.activities;

import android.content.Context;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;

import java.util.ArrayList;
import java.util.List;

public class JobPost extends RunApp {
    private Context viewContext;
    private PostController controller;

    private EditText title;
    private EditText description;
    private EditText amount;
    private EditText when;
    private EditText location;
    private EditText duration;
    private Spinner rate;
    private Spinner category;
    private Spinner urgency;
    private Button postButton;

    private String titleText;
    private String descriptionText;
    private String amountText;
    private String dateText;
    private String locationText;
    private String durationText;
    private String rateText;
    private String categoryText;
    private String urgencyText;
    private String message;

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.job_post);
        setViewCompat(this);

        viewContext = JobPost.this;
        this.dependencyInjection();
        this.initializeUI();
        this.loadRateSpinner();
        this.loadCategorySpinner();
        this.loadUrgencySpinner();
        this.setupListeners();
        this.message = "";
    }
    private void initializeUI() {
        title = findViewById(R.id.title);
        description = findViewById(R.id.description);
        rate = findViewById(R.id.rate);
        amount = findViewById(R.id.amount);
        when = findViewById(R.id.when);
        location = findViewById(R.id.location);
        duration = findViewById(R.id.duration);
        category = findViewById(R.id.category);
        urgency = findViewById(R.id.urgency);
        postButton = findViewById(R.id.postButton);
    }

    public void loadRateSpinner() {
        List<String> rates = new ArrayList<>();
        rates.add("Select Rate");
        rates.add("Fixed");
        rates.add("Hourly");
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, rates);
        spinnerAdapter.setDropDownViewResource(androidx.appcompat.R.layout.support_simple_spinner_dropdown_item);
        rate.setAdapter(spinnerAdapter);
    }

    public void loadCategorySpinner() {
        List<String> categories = new ArrayList<>();
        categories.add("Select Job Category");
        categories.add("Babysitting");
        categories.add("Yard Work");
        categories.add("Manual Labour");
        categories.add("Technology");
        categories.add("Tutoring");
        categories.add("Cleaning");
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, categories);
        spinnerAdapter.setDropDownViewResource(androidx.appcompat.R.layout.support_simple_spinner_dropdown_item);
        category.setAdapter(spinnerAdapter);
    }

    public void loadUrgencySpinner() {
        List<String> urgencies = new ArrayList<>();
        urgencies.add("Select Urgency Level");
        urgencies.add("Low");
        urgencies.add("High");
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, urgencies);
        spinnerAdapter.setDropDownViewResource(androidx.appcompat.R.layout.support_simple_spinner_dropdown_item);
        urgency.setAdapter(spinnerAdapter);
    }

    private void setupListeners() {
        postButton.setOnClickListener(v -> {
            if (validateInput()) onClick();
        });
    }

    private boolean validateInput () {
        titleText = title.getText().toString().trim();
        descriptionText = description.getText().toString().trim();
        amountText = amount.getText().toString().trim();
        dateText = when.getText().toString().trim();
        locationText = location.getText().toString().trim();
        durationText = duration.getText().toString().trim();
        rateText = rate.getSelectedItem().toString().trim();
        categoryText = category.getSelectedItem().toString().trim();
        urgencyText = urgency.getSelectedItem().toString().trim();

        return true;
    }

    public void dependencyInjection() {
        this.controller = new PostController(this.authManager);
    }

    public void dependencyInjection(PostController controller) {
        this.controller = controller;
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
        post.setPostModel(titleText, locationText, durationText, amountText, descriptionText, categoryText, dateText, urgencyText, rateText);
        this.controller.createNewPost(firebaseResponse, post);
    }
}
