package com.example.quickcash.activities;

import android.content.Context;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.LayoutRes;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.NotificationsController;
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.NotificationModel;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.lib.GenericAdapter;
import com.example.quickcash.utils.lib.Logger;

import java.util.ArrayList;
import java.util.List;

public class Notifications extends RunApp {
    private Context viewContext;
    private NotificationsController notificationController;
    private PostController postController;
    private UserController userController;

    //dont use these for storing user info, only here to pull data for firebase
    private PostModel postPuller;

    private TextView notificationsHeading;
    private TextView notificationsEmpty;
    private RecyclerView notificationsRecycler;
    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;

    private boolean isEmployer;
    private List<NotificationModel> unreadNotifications;

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.notifications);
        setViewCompat(this);

        //dont touch this!!
        postPuller = new PostModel();

        viewContext = Notifications.this;
        this.initializeUI();

        boolean isDebug = getIntent().getBooleanExtra(EnvironmentConstants.DEBUG_TAG, true) && EnvironmentSettings.DEBUG;

        if (!isDebug) {
            this.dependencyInjection();
            isEmployer = (authManager.getUserModel().role).equals(FieldConstants.ROLE_TYPES.EMPLOYER);
            notificationsSwitcher();
            this.setupListeners();
            onLoad();
        }
    }

    private void dependencyInjection() {
        // Used when regularly running app.
        this.notificationController = new NotificationsController();
        this.postController = new PostController(this.authManager);
    }

    public void dependencyInjection(NotificationsController controller, PostController postController) {
        // Used when testing with mocks.
        this.notificationController = controller;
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
        } else {
            notificationsHeading.setText(R.string.recommended_jobs);
        }
    }

    public void showRecyclerView () {
        notificationsRecycler.setVisibility(View.VISIBLE);
        notificationsEmpty.setVisibility(View.GONE);
    }

    private void loadNotifications () {
        if (unreadNotifications.isEmpty()) return;
        showRecyclerView();

        notificationsRecycler.setLayoutManager(new LinearLayoutManager(this));

        GenericAdapter<NotificationModel> adapter = new GenericAdapter<>(
                unreadNotifications,
                isEmployer ? R.layout.recommended_user_fragment : R.layout.job_fragment,
                (itemView, notification, pos) -> {
                    if (!isEmployer) {
                        TextView title = itemView.findViewById(R.id.postTitle);
                        TextView employerName = itemView.findViewById(R.id.employerName);
                        TextView jobType = itemView.findViewById(R.id.jobType);
                        TextView startDate = itemView.findViewById(R.id.startDate);
                        TextView pay = itemView.findViewById(R.id.pay);
                        TextView duration = itemView.findViewById(R.id.duration);
                        TextView urgency = itemView.findViewById(R.id.urgency);

                        title.setText(notification.postTitle);
                        employerName.setText(notification.posterName);
                        jobType.setText(notification.postCategory);
                        startDate.setText(notification.postDate);
                        pay.setText(notification.payRate);
                        duration.setText(notification.duration);
                        urgency.setText(notification.urgency);
                    } else {
                        TextView accountName = itemView.findViewById(R.id.accountName);
                        TextView recommendedJob = itemView.findViewById(R.id.recommendedJob);

                        accountName.setText(notification.matchedUserName);
                        recommendedJob.setText(notification.postTitle);
                    }

                    //click listener
                    notificationListener(itemView, isEmployer ? notification.userId : notification.postId);
                }
        );

        notificationsRecycler.setAdapter(adapter);
    }

    public void notificationListener (View itemView, String typeId) {
        itemView.setOnClickListener(v -> {
            if (isEmployer) {
                //uncomment this once us5 is merged in
                //moveToPublicProfileActivity(viewContext, typeId);
            } else {
                FirebaseCallback<PostModel> firebaseResponse = new FirebaseCallback<>() {
                    @Override
                    public void onSuccess(Response<PostModel> response) {
                        showItemDetails(viewContext, response.data);
                    }

                    @Override
                    public void onError(Response<PostModel> response) {
                        Logger.error(EnvironmentConstants.FIREBASE_DATABASE_TAG, "Firebase failed to return anything");
                    }
                };

                List<String> nestedDoc = new ArrayList<>();
                nestedDoc.add(typeId);
                postPuller.readDocument(firebaseResponse, nestedDoc, PostModel.class);
            }
        });
    }

    private void onLoad () {
        FirebaseCallback<List<NotificationModel>> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<List<NotificationModel>> response) {
                unreadNotifications = response.data;
                loadNotifications();
            }

            @Override
            public void onError(Response<List<NotificationModel>> response) {
                Logger.warning(EnvironmentConstants.FIREBASE_DATABASE_TAG, "Failed to pull notifications");
            }
        };

        notificationController.getAllUnreadUserNotifications(this.authManager.getUID(), firebaseResponse);
    }
}
