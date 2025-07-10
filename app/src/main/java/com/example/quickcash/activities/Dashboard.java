package com.example.quickcash.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.DashboardController;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.InputConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.lib.Logger;
import com.example.quickcash.utils.services.JobSearchRecycler;
import com.example.quickcash.utils.validation.DashboardValidation;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Dashboard extends RunApp implements JobSearchRecycler.ItemClickListener {
    private Context viewContext;
    private DashboardController controller;
    private UserController userController;
    private PostController postController;
    private DashboardValidation validator;

    private TextView welcomeMessage;
    private TextView accountName;
    private ImageView userPicture;
    private LinearLayout activePosts;
    private LinearLayout activeJobs;
    private LinearLayout completedJobs;
    private LinearLayout totalIncomeLayout;
    private TextView activePostsTitle;
    private TextView activePostsEmpty;
    private TextView activeJobsEmpty;
    private TextView completedJobsEmpty;
    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;
    private RecyclerView activePostsContent;
    private RecyclerView activeJobsContent;
    private RecyclerView completedJobsContent;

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
            onLoad();

            try {
                validator.isLoggedIn(this.authManager);
            } catch (Exception e) {
                Logger.error(EnvironmentConstants.FIREBASE_AUTH_TAG, "Auth Failure: This user is not logged in");
                moveToLoginActivity(this);
            }
        }
    }

    private void initializeUI() {
        welcomeMessage = findViewById(R.id.welcomeMessage);
        accountName = findViewById(R.id.accountName);
        userPicture = findViewById(R.id.userPicture);
        activePosts = findViewById(R.id.activePosts);
        activeJobs = findViewById(R.id.activeJobs);
        completedJobs = findViewById(R.id.completedJobs);
        activePostsTitle = findViewById(R.id.activePostsTitle);
        activePostsEmpty = findViewById(R.id.activePostsEmpty);
        activeJobsEmpty = findViewById(R.id.activeJobsEmpty);
        totalIncomeLayout = findViewById(R.id.totalIncomeContainer);
        completedJobsEmpty = findViewById(R.id.completedJobsEmpty);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
        activePostsContent = findViewById(R.id.activePostsRecyclerView);
        activeJobsContent = findViewById(R.id.activeJobsRecyclerView);
        completedJobsContent = findViewById(R.id.completedJobsRecyclerView);
    }

    private void setupListeners() {
        homeButton.setOnClickListener(v -> {
            moveToDashboardActivity(viewContext);
        });

        profileButton.setOnClickListener(v -> {
            moveToAccountSettingsActivity(viewContext);
        });

        postingsButton.setOnClickListener(v -> {
            if (controller.getUserRole().equals(InputConstants.ROLE_TYPES.get(2))) moveToJobSearchActivity(viewContext);
            if (controller.getUserRole().equals(InputConstants.ROLE_TYPES.get(1))) moveToJobPostActivity(viewContext);
        });
    }

    private void dependencyInjection() {
        // Used when regularly running app.
        this.controller = new DashboardController(this.authManager);
        this.userController = new UserController(this.authManager);
        this.postController = new PostController(this.authManager);
        this.validator = new DashboardValidation();
    }

    public void dependencyInjection(AuthManager authManager, PostController postController, DashboardController controller, UserController userController) {
        // Used when testing with mocks.
        this.authManager = authManager;
        this.controller = controller;
        this.userController = userController;
        this.postController = postController;
        this.validator = new DashboardValidation();

        onLoad();
    }

    public void dashboardSwitcher() {
        String userRole = controller.getUserRole();
        String validatedRole = validator.isUserType(controller.getCurrentUser());

        if (!validatedRole.equals(userRole)) {
            Logger.error(EnvironmentConstants.VALIDATOR_TAG, String.format("Fatal Error: Role: %s is not possible to attain", validatedRole));
            moveToLoginActivity(this);
        }

        dashboardSwitcher(userRole);
    }

    public void dashboardSwitcher(String userRole) {
        boolean isEmployer = userRole != null && userRole.equals(InputConstants.ROLE_TYPES.get(1));
        postingsButton.setImageResource(isEmployer ? R.drawable.create_post_button : R.drawable.postings_button);
        totalIncomeLayout.setVisibility(isEmployer ? View.GONE : View.VISIBLE);
        if (activePosts != null) activePosts.setVisibility(isEmployer ? View.VISIBLE : View.GONE);
    }

    private void viewRecyclerPopulator(RecyclerView recyclerView, TextView viewMessage, List<PostModel> posts) {
        if (posts.isEmpty()) {
            viewMessage.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            viewMessage.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            JobSearchRecycler recycler = new JobSearchRecycler(viewContext, posts);
            LinearLayoutManager layoutManager = new LinearLayoutManager(viewContext);

            recyclerView.setLayoutManager(layoutManager);
            recycler.setItemClickListener(recycler, this::onItemClick);
            recyclerView.setAdapter(recycler);
        }
    }

    private void loadEmployerPosts () {
        List<PostModel> posts = postController.allPosts;

        Map<String, Object> filters = new HashMap<>();
        filters.put("employerId", this.authManager.getUID());
        filters.put("accepted", false);
        filters.put("completed", false);
        filters.put("deleted", false);
        List<PostModel> activePostsList = postController.dynamicFiltering(filters, posts);

        filters.put("accepted", true);
        filters.put("completed", false);
        filters.put("deleted", false);
        List<PostModel> currentlyRunningJobsList = postController.dynamicFiltering(filters, posts);

        filters.put("completed", true);
        List<PostModel> completedJobsList = postController.dynamicFiltering(filters, posts);

        if (!activePostsList.isEmpty()) viewRecyclerPopulator(activePostsContent, activePostsEmpty, activePostsList);
        if (!currentlyRunningJobsList.isEmpty()) viewRecyclerPopulator(activeJobsContent, activeJobsEmpty, currentlyRunningJobsList);
        if (!completedJobsList.isEmpty()) viewRecyclerPopulator(completedJobsContent, completedJobsEmpty, completedJobsList);
    }

    private void loadEmployeePosts () {
        List<PostModel> posts = postController.allPosts;

        Map<String, Object> filters = new HashMap<>();
        filters.put("employeeId", this.authManager.getUID());
        filters.put("accepted", true);
        filters.put("completed", false);
        filters.put("deleted", false);

        List<PostModel> currentlyRunningJobsList = postController.dynamicFiltering(filters, posts);

        filters.put("completed", true);
        List<PostModel> completedJobsList = postController.dynamicFiltering(filters, posts);

        if (!currentlyRunningJobsList.isEmpty()) viewRecyclerPopulator(activeJobsContent, activeJobsEmpty, currentlyRunningJobsList);
        if (!completedJobsList.isEmpty()) viewRecyclerPopulator(completedJobsContent, completedJobsEmpty, completedJobsList);
    }

    public void onLoad() {
        FirebaseCallback<UserModel> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<UserModel> response) {
                UserModel user = response.data;
                controller.setCurrentUser(user);
                authManager.setUserModel(user);

                if (accountName != null) accountName.setText(controller.getUserName());

                dashboardSwitcher();

                FirebaseCallback<List<PostModel>> firebaseResponse = new FirebaseCallback<>() {
                    @Override
                    public void onSuccess(Response<List<PostModel>> response) {

                        boolean isEmployer = user.role.equals(InputConstants.ROLE_TYPES.get(1));

                        if (isEmployer)
                            loadEmployerPosts();
                        else
                            loadEmployeePosts();
                    }

                    @Override
                    public void onError(Response<List<PostModel>> response) {}
                };

                postController.compilePostingsList(firebaseResponse);
            }

            @Override
            public void onError(Response<UserModel> response) {
                Logger.error(EnvironmentConstants.FIREBASE_AUTH_TAG, "Fatal Error: No user attached to login");
            }
        };

        controller.getUser(firebaseResponse);
    }

    @Override
    public void onItemClick(JobSearchRecycler recycler, View view, int position) {
        PostModel selected = recycler.getPost(position);
        showItemDetails(viewContext, selected);
    }
}
