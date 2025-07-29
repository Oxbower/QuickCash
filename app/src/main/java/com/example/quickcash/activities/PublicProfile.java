package com.example.quickcash.activities;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.DashboardController;
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.lib.Logger;
import com.example.quickcash.utils.services.JobSearchRecycler;
import com.example.quickcash.utils.validation.DashboardValidation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PublicProfile extends RunApp implements JobSearchRecycler.ItemClickListener  {
    private Context viewContext;
    private DashboardController controller;
    private PostController postController;
    private DashboardValidation validator;

    private TextView accountName;
    private TextView userRating;
    private LinearLayout totalIncomeLayout;
    private TextView completedJobsEmpty;
    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;
    private Button addToFavButton;
    private RecyclerView completedJobsContent;
    private String otherUserID;

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.public_profile);
        setViewCompat(this);

        viewContext = PublicProfile.this;
        this.initializeUI();
        this.setupListeners();

        boolean isDebug = getIntent().getBooleanExtra(EnvironmentConstants.DEBUG_TAG, true) && EnvironmentSettings.DEBUG;
        this.otherUserID = getIntent().getStringExtra("user");

        if (!isDebug) {
            dependencyInjection();
            onLoad();
        }
    }

    private void dependencyInjection() {
        // Used when regularly running app.
        this.controller = new DashboardController(this.authManager);
        this.postController = new PostController(this.authManager);
        this.validator = new DashboardValidation();
    }

    public void dependencyInjection(AuthManager authManager, PostController postController, DashboardController controller) {
        // Used when testing with mocks.
        this.authManager = authManager;
        this.controller = controller;
        this.postController = postController;
        this.validator = new DashboardValidation();

        onLoad();
    }

    private void initializeUI() {
        accountName = findViewById(R.id.accountName);
        userRating = findViewById(R.id.userRating);
        totalIncomeLayout = findViewById(R.id.totalIncomeContainer);
        completedJobsEmpty = findViewById(R.id.pastJobsEmpty);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
        addToFavButton = findViewById(R.id.addFavouritesButton);
        completedJobsContent = findViewById(R.id.pastJobsRecyclerView);
    }

    private void setupListeners() {
        homeButton.setOnClickListener(v -> moveToDashboardActivity(viewContext));
        profileButton.setOnClickListener(v -> moveToAccountSettingsActivity(viewContext));
        //TODO: logic for ↴
        //addToFavButton.setOnClickListener(v -> PublicProfileController.addToFavourites());

        postingsButton.setOnClickListener(v -> {
            if (controller.getUserRole().equals(FieldConstants.ROLE_TYPES.EMPLOYEE)) moveToJobSearchActivity(viewContext);
            if (controller.getUserRole().equals(FieldConstants.ROLE_TYPES.EMPLOYER)) moveToJobPostActivity(viewContext);
        });
    }

    public void profileSwitcher() {
        String userRole = controller.getUserRole();
        String validatedRole = validator.isUserType(controller.getCurrentUser());

        if (!validatedRole.equals(userRole)) {
            Logger.error(EnvironmentConstants.VALIDATOR_TAG, String.format("Fatal Error: Role: %s is not possible to attain", validatedRole));
            moveToLoginActivity(this);
        }

        profileSwitcher(userRole);
    }

    public void profileSwitcher(String userRole) {
        boolean isEmployer = userRole != null && userRole.equals(FieldConstants.ROLE_TYPES.EMPLOYER);
        postingsButton.setImageResource(isEmployer ? R.drawable.create_post_button : R.drawable.postings_button);
        totalIncomeLayout.setVisibility(isEmployer ? View.GONE : View.VISIBLE);
    }

    private void viewRecyclerPopulator(RecyclerView recyclerView, TextView viewMessage, List<PostModel> posts) {
        if (posts.isEmpty()) {
            viewMessage.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            viewMessage.setVisibility(View.GONE);
            JobSearchRecycler recycler = new JobSearchRecycler(viewContext, posts);
            LinearLayoutManager layoutManager = new LinearLayoutManager(viewContext);

            recyclerView.setLayoutManager(layoutManager);
            recycler.setItemClickListener(recycler, this);
            recyclerView.setAdapter(recycler);
        }
    }

    private void loadEmployerPosts () {
        List<PostModel> posts = postController.allPosts;
        Map<String, Object> filters = new HashMap<>();

        filters.put(FieldConstants.PostModelAttributes.EMPLOYER_ID, otherUserID);
        filters.put(FieldConstants.PostModelAttributes.ACCEPTED, true);
        filters.put(FieldConstants.PostModelAttributes.DELETED, false);
        filters.put(FieldConstants.PostModelAttributes.COMPLETED, true);
        List<PostModel> completedJobsList = postController.dynamicFiltering(filters, posts);

        if (!completedJobsList.isEmpty()) viewRecyclerPopulator(completedJobsContent, completedJobsEmpty, completedJobsList);
    }

    private void loadEmployeePosts () {
        List<PostModel> posts = postController.allPosts;
        Map<String, Object> filters = new HashMap<>();

        filters.put(FieldConstants.PostModelAttributes.EMPLOYEE_ID, otherUserID);
        filters.put(FieldConstants.PostModelAttributes.ACCEPTED, true);
        filters.put(FieldConstants.PostModelAttributes.DELETED, false);
        filters.put(FieldConstants.PostModelAttributes.COMPLETED, true);
        List<PostModel> completedJobsList = postController.dynamicFiltering(filters, posts);

        if (!completedJobsList.isEmpty()) viewRecyclerPopulator(completedJobsContent, completedJobsEmpty, completedJobsList);
    }

    public void onLoad() {
        FirebaseCallback<UserModel> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<UserModel> response) {
                UserModel user = response.data;
                controller.setCurrentUser(user);

                if (accountName != null) accountName.setText(controller.getUserName());
                userRating.setText(user.getPercentPositive());
                profileSwitcher();

                FirebaseCallback<List<PostModel>> firebaseResponse = new FirebaseCallback<>() {
                    @Override
                    public void onSuccess(Response<List<PostModel>> response) {
                        boolean isEmployer = user.role.equals(FieldConstants.ROLE_TYPES.EMPLOYER);

                        if (isEmployer) loadEmployerPosts();
                        else loadEmployeePosts();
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

        UserModel user = new UserModel();
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(otherUserID);
        user.readDocument(firebaseResponse, nestedDoc, UserModel.class);
    }

    @Override
    public void onItemClick(JobSearchRecycler recycler, View view, int position) {
        PostModel selected = recycler.getPost(position);
        showItemDetails(viewContext, selected);
    }
}
