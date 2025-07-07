package com.example.quickcash.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.DashboardController;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.lib.Logger;
import com.example.quickcash.utils.validation.DashboardValidation;
import com.example.quickcash.utils.validation.JobValidation;

import java.util.Collections;
import java.util.List;

public class Dashboard extends RunApp {
    private Context viewContext;
    private DashboardController controller;
    private UserController userController;
    private DashboardValidation validator;

    private TextView welcomeMessage;
    private TextView userName;
    private ImageView userPicture;
    private LinearLayout activePosts;
    private LinearLayout activeJobs;
    private LinearLayout completedJobs;
    private TextView activePostsTitle;
    private TextView activePostsEmpty;
    private TextView activeJobsEmpty;
    private TextView completedJobsEmpty;
    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;
    private ImageButton logoutButton;
    private LinearLayout activePostsContent;
    private LinearLayout activeJobsContent;
    private LinearLayout completedJobsContent;

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.dashboard);
        setViewCompat(this);

        viewContext = Dashboard.this;
        this.initializeUI();
        this.setupListeners();

        boolean isDebug = getIntent().getBooleanExtra("DEBUG", true) && EnvironmentSettings.DEBUG;

        if (!isDebug) {
            dependencyInjection();
//            boolean testMode = getIntent().getBooleanExtra("testMode", false);
//            if (testMode) {
//                runTestMode();
//            } else {
            onLoad();
//            }

            try {
                validator.isLoggedIn(this.authManager);
            } catch (Exception e) {
                Logger.error(EnvironmentConstants.FIREBASE_AUTH_TAG, "Auth Failure: This user is not logged in");
                startActivity(new Intent(this, Login.class));
                finish();
            }
        }
    }
//    private void runTestMode() {
//        PostModel job = new PostModel();
//        job.id            = job.new UniqueID("testUser","testPost");
//        job.title         = "Travelling Companion";
//        job.address       = "Frodo Baggins";
//        job.duration      = "7";
//        job.durationUnit  = "months";
//        job.rate          = "Hourly";
//        job.pay           = "0";
//        job.description   = "Demo";
//        job.category      = "DemoCat";
//        job.startDate     = "2025-07-10";
//        job.urgency       = "High";
//        job.activated     = true;
//        job.completed     = false;
//
//        loadJobsIntoDashboard(Collections.singletonList(job), false);
//    }

    private void initializeUI() {
        welcomeMessage = findViewById(R.id.welcomeMessage);
        userName = findViewById(R.id.userName);
        userPicture = findViewById(R.id.userPicture);
        activePosts = findViewById(R.id.activePosts);
        activeJobs = findViewById(R.id.activeJobs);
        completedJobs = findViewById(R.id.completedJobs);
        completedJobs = findViewById(R.id.completedJobs);
        activePostsTitle = findViewById(R.id.activePostsTitle);
        activePostsEmpty = findViewById(R.id.activePostsEmpty);
        activeJobsEmpty = findViewById(R.id.activeJobsEmpty);
        completedJobsEmpty = findViewById(R.id.completedJobsEmpty);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
        logoutButton = findViewById(R.id.logoutButton);
        activePostsContent    = findViewById(R.id.activePostsContent);
        activeJobsContent     = findViewById(R.id.activeJobsContent);
        completedJobsContent  = findViewById(R.id.completedJobsContent);
    }

    private void setupListeners() {
        homeButton.setOnClickListener(v -> {
            Toast.makeText(this, "Home clicked", Toast.LENGTH_SHORT).show();
        });

        profileButton.setOnClickListener(v -> {
            Toast.makeText(this, "Profile clicked", Toast.LENGTH_SHORT).show();
        });

        postingsButton.setOnClickListener(v -> {
            Toast.makeText(this, "Postings clicked", Toast.LENGTH_SHORT).show();
            if (controller.getUserRole().equalsIgnoreCase("Employer")) moveToJobPostActivity(viewContext);
        });

        logoutButton.setOnClickListener(v -> {
            Toast.makeText(this, "Logout clicked", Toast.LENGTH_SHORT).show();
            userController.logout();
            moveToLoginActivity(viewContext);
        });
    }

    private void dependencyInjection() {
        this.controller = new DashboardController(this.authManager);
        this.userController = new UserController(this.authManager);
        this.validator = new DashboardValidation();
    }

    public void dependencyInjection(AuthManager authManager, DashboardController controller, UserController userController) {
        this.authManager = authManager;
        this.controller = controller;
        this.userController = userController;
        this.validator = new DashboardValidation();

        onLoad();
    }

    public void dashboardSwitcher() {
        String userRole = controller.getUserRole();
        String validatedRole = validator.isUserType(controller.getCurrentUser());

        if (!validatedRole.equals(userRole)) {
            Logger.error(EnvironmentConstants.VALIDATOR_TAG, String.format("Fatal Error: Role: %s is not possible to attain", validatedRole));
            startActivity(new Intent(this, Login.class));
            finish();
        }

        Logger.debug(EnvironmentConstants.ESPRESSO_TAG, "current user role: " + userRole);
        dashboardSwitcher(userRole);
    }

    public void dashboardSwitcher(String userRole) {
        boolean isEmployer = userRole != null && userRole.equalsIgnoreCase("Employer");
        if (activePosts != null) activePosts.setVisibility(isEmployer ? View.VISIBLE : View.GONE);
    }

    public void onLoad() {
        controller.getUser(new FirebaseCallback<UserModel>() {
            @Override
            public void onSuccess(Response<UserModel> userResp) {
                UserModel user = userResp.data;
                controller.setCurrentUser(user);

                if (userName != null) userName.setText(controller.getUserName());

                dashboardSwitcher();

//                boolean isEmployer = "Employer".equalsIgnoreCase(controller.getUserRole());
//
//                controller.getPostByPoster(new FirebaseCallback<List<PostModel>>() {
//                    @Override
//                    public void onSuccess(Response<List<PostModel>> jobsResp) {
//                        loadJobsIntoDashboard(jobsResp.data, isEmployer);
//                    }
//                    @Override
//                    public void onError(Response<List<PostModel>> r) {
//                        Toast.makeText(Dashboard.this,
//                                "Failed to load jobs", Toast.LENGTH_SHORT).show();
//                    }
//                });
            }
            @Override
            public void onError(Response<UserModel> r) {
                Logger.error(EnvironmentConstants.FIREBASE_AUTH_TAG,
                        "Fatal Error: No user attached to login");
            }
        });
    }


//    private void loadJobsIntoDashboard(List<PostModel> jobs, boolean isEmployer) {
//
//        activePostsContent   .removeAllViews();
//        activeJobsContent    .removeAllViews();
//        completedJobsContent .removeAllViews();
//
//        LayoutInflater inflater = LayoutInflater.from(this);
//
//        for (PostModel post : jobs) {
//            JobValidation.JobStatusView viewType =
//                    JobValidation.getJobViewForUser(post, isEmployer);
//
//            if (viewType == JobValidation.JobStatusView.HIDDEN) continue;
//
//
//            View jobView = inflater.inflate(R.layout.short_posting,
//                    activeJobsContent, false);
//
//            ((TextView) jobView.findViewById(R.id.jobTitle))
//                    .setText(post.title);
//            ((TextView) jobView.findViewById(R.id.tag1))
//                    .setText(post.address);
//            ((TextView) jobView.findViewById(R.id.tag2))
//                    .setText(post.duration + " " + post.durationUnit);
//            ((TextView) jobView.findViewById(R.id.tag3))
//                    .setText((post.rate.equalsIgnoreCase("Hourly") ? "$" : "")
//                            + post.pay
//                            + (post.rate.equalsIgnoreCase("Hourly") ? "/hr" : ""));
//
//
//            jobView.setOnClickListener(v -> {
//                Intent i = new Intent(Dashboard.this, PostingDetails.class);
//                i.putExtra("posterId", post.id.posterId);
//                i.putExtra("postId",   post.id.postId);
//                startActivity(i);
//            });
//
//            switch (viewType) {
//                case ACTIVE_POSTING:
//                    activePosts.setVisibility(View.VISIBLE);
//                    activePostsContent.setVisibility(View.VISIBLE);
//                    activePostsContent.addView(jobView);
//                    break;
//                case ACTIVE_JOB:
//                    activeJobs.setVisibility(View.VISIBLE);
//                    activeJobsContent.setVisibility(View.VISIBLE);
//                    activeJobsContent.addView(jobView);
//                    break;
//                case COMPLETED_JOB:
//                    completedJobs.setVisibility(View.VISIBLE);
//                    completedJobsContent.setVisibility(View.VISIBLE);
//                    completedJobsContent.addView(jobView);
//                    break;
//            }
//        }
//        activePostsEmpty   .setVisibility(activePostsContent.getChildCount()==0
//                ? View.VISIBLE : View.GONE);
//        activeJobsEmpty    .setVisibility(activeJobsContent.getChildCount()==0
//                ? View.VISIBLE : View.GONE);
//        completedJobsEmpty .setVisibility(completedJobsContent.getChildCount()==0
//                ? View.VISIBLE : View.GONE);
//    }

}
