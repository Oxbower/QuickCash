package com.example.quickcash.activities;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.NotificationsController;
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.services.JobSearchRecycler;

public class Notifications extends RunApp {
    private Context viewContext;
    private NotificationsController controller;
    private PostController postController;

    private TextView notificationsHeading;
    private TextView notificationsEmpty;
    private RecyclerView notificationsRecycler;
    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;

    private boolean isEmployer;

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.notifications);
        setViewCompat(this);

        viewContext = Notifications.this;
        isEmployer = authManager.getUserModel().role.equals(FieldConstants.ROLE_TYPES.EMPLOYER);
        this.initializeUI();
        this.setupListeners();

        boolean isDebug = getIntent().getBooleanExtra(EnvironmentConstants.DEBUG_TAG, true) && EnvironmentSettings.DEBUG;

        if (!isDebug) {
            dependencyInjection();
            onLoad();
        }
    }

    private void dependencyInjection() {
        // Used when regularly running app.
        this.controller = new NotificationsController();
        this.postController = new PostController(this.authManager);
    }

    public void dependencyInjection(NotificationsController controller, PostController postController) {
        // Used when testing with mocks.
        this.controller = controller;
        this.postController = postController;

        onLoad();
    }

    private void initializeUI() {
        notificationsHeading = findViewById(R.id.notificationsHeading);
        notificationsEmpty = findViewById(R.id.notificationsEmpty);
        notificationsRecycler = findViewById(R.id.notificationRecyclerView);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
    }

    private void setupListeners() {
        homeButton.setOnClickListener(v -> moveToDashboardActivity(viewContext));
        profileButton.setOnClickListener(v -> moveToAccountSettingsActivity(viewContext));
        postingsButton.setOnClickListener(v -> {
            if (isEmployer) moveToJobPostActivity(viewContext);
            else moveToJobSearchActivity(viewContext);
        });
    }

    public void notificationsSwitcher() {
        if (isEmployer) {
            postingsButton.setImageResource(R.drawable.create_post_button);
            notificationsHeading.setText(R.string.recommended_employees);
        }
    }

    private void loadEmployeeNotifications() {

    }

    private void loadEmployerNotifications() {

    }

    @Override
    public void onItemClick(JobSearchRecycler recycler, View view, int position) {
        PostModel selected = recycler.getPost(position);
        showItemDetails(viewContext, selected);
    }
}
