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
import com.example.quickcash.controllers.FavouriteController;
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.models.FavouriteModel;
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
    private FavouriteController favouriteController;
    private UserModel user;


    private TextView accountName;
    private TextView userRating;
    private LinearLayout totalIncomeLayout;
    private TextView postsTitle;
    private TextView completedJobsEmpty;
    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;
    private Button addToFavButton;
    private TextView statusLabel;
    private RecyclerView completedJobsContent;
    private String otherUserID;

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.public_profile);
        setViewCompat(this);

        viewContext = PublicProfile.this;
        this.initializeUI();

        boolean isDebug = getIntent().getBooleanExtra(EnvironmentConstants.DEBUG_TAG, true) && EnvironmentSettings.DEBUG;
        this.otherUserID = getIntent().getStringExtra("user");

        if (!isDebug) {
            dependencyInjection();
            this.setupListeners();
            onLoad();
        }
    }

    private void dependencyInjection() {
        // Used when regularly running app.
        this.controller = new DashboardController(this.authManager);
        this.postController = new PostController(this.authManager);
        this.favouriteController = new FavouriteController(this.authManager);
        this.user = new UserModel();
    }

    public void dependencyInjection(AuthManager authManager, PostController postController, DashboardController controller, String otherUserID, UserModel user) {
        // Used when testing with mocks.
        this.authManager = authManager;
        this.controller = controller;
        this.postController = postController;
        this.otherUserID = otherUserID;
        this.user = user;
        setupListeners();
        onLoad();
    }

    private void initializeUI() {
        accountName = findViewById(R.id.accountName);
        userRating = findViewById(R.id.userRating);
        totalIncomeLayout = findViewById(R.id.totalIncomeContainer);
        postsTitle = findViewById(R.id.pastJobsTitle);
        completedJobsEmpty = findViewById(R.id.pastJobsEmpty);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
        addToFavButton = findViewById(R.id.addFavouritesButton);
//        addToFavButton.setVisibility(View.GONE);
        statusLabel = findViewById(R.id.statusLabel);
        completedJobsContent = findViewById(R.id.pastJobsRecyclerView);
    }

    private void setupListeners() {
        homeButton.setOnClickListener(v -> moveToDashboardActivity(viewContext));
        profileButton.setOnClickListener(v -> moveToAccountSettingsActivity(viewContext));
        postingsButton.setOnClickListener(v -> {
            if (authManager.getUserModel().role.equals(FieldConstants.ROLE_TYPES.EMPLOYEE)) moveToJobSearchActivity(viewContext);
            if (authManager.getUserModel().role.equals(FieldConstants.ROLE_TYPES.EMPLOYER)) moveToJobPostActivity(viewContext);
        });
    }

    private void setupAddToFavouritesListener(String otherUserID) {
        addToFavButton.setOnClickListener(v -> {
            favouriteController.addToFavourites(otherUserID, new FirebaseCallback<>() {
                @Override
                public void onSuccess(Response<FavouriteModel> response) {
                    addToFavButton.setEnabled(false);
                    String currentUserRole = authManager.getUserModel().role;
                    String message = currentUserRole.equals(FieldConstants.ROLE_TYPES.EMPLOYER) ? EnvironmentConstants.EMPLOYEE_ADDED_TO_FAVOURITES : EnvironmentConstants.EMPLOYER_ADDED_TO_FAVOURITES;
                    statusLabel.setText(message);
                    statusLabel.setVisibility(View.VISIBLE);
                }

                @Override
                public void onError(Response<FavouriteModel> response) {
                    statusLabel.setText(EnvironmentConstants.FAILED_TO_ADD_TO_FAVOURITES);
                    statusLabel.setVisibility(View.VISIBLE);
                }
            });
        });
    }

    public void profileSwitcher(String userRole) {
        userRole = authManager.getUserModel().role;
        boolean isEmployer = userRole != null && userRole.equals(FieldConstants.ROLE_TYPES.EMPLOYER);
        postingsButton.setImageResource(isEmployer ? R.drawable.postings_button : R.drawable.create_post_button);
        totalIncomeLayout.setVisibility(isEmployer ? View.VISIBLE : View.GONE);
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

    public void onLoad() {
        FirebaseCallback<UserModel> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<UserModel> response) {
                UserModel user = response.data;
                controller.setCurrentUser(user);

                if (user.role.equals(FieldConstants.ROLE_TYPES.EMPLOYER)) {
                    postsTitle.setText(R.string.job_posts_history);
                } else {
                    postsTitle.setText(R.string.previously_completed_jobs);
                }

                if (accountName != null) accountName.setText(controller.getUserName());
                userRating.setText(user.getPercentPositive());
                Logger.info("AAAAAAAAAAAAAAAAAAAAAAAAAAAAA", authManager.getUserModel().role);
                profileSwitcher(authManager.getUserModel().role);
                addToFavouriteHandler(otherUserID);

                FirebaseCallback<List<PostModel>> postCallback = new FirebaseCallback<>() {
                    @Override
                    public void onSuccess(Response<List<PostModel>> response) {
//                        viewRecyclerPopulator(completedJobsContent, completedJobsEmpty, response.data);
                    }

                    @Override
                    public void onError(Response<List<PostModel>> response) {}
                };

                if (user.role.equals(FieldConstants.ROLE_TYPES.EMPLOYER)) {
                    postController.getPostByPoster(otherUserID, postCallback);
                } else {
                    postController.getCompletedJobsByEmployee(otherUserID, postCallback);
                }
            }

            @Override
            public void onError(Response<UserModel> response) {
                Logger.error(EnvironmentConstants.FIREBASE_AUTH_TAG, "Fatal Error: No user attached to login");
            }
        };

        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(otherUserID);
        user.readDocument(firebaseResponse, nestedDoc, UserModel.class);
    }

    @Override
    public void onItemClick(JobSearchRecycler recycler, View view, int position) {
        PostModel selected = recycler.getPost(position);
        showItemDetails(viewContext, selected);
    }

    public void addToFavouriteHandler(String otherUserID) {
        String loggedInUser = authManager.getUID();
        String loggedInUserRole = authManager.getUserModel().role;
        addToFavButton.setVisibility(View.VISIBLE);
        setupAddToFavouritesListener(otherUserID);

        String employerId = loggedInUserRole.equals(FieldConstants.ROLE_TYPES.EMPLOYER) ? loggedInUser : otherUserID;
        String employeeId = loggedInUserRole.equals(FieldConstants.ROLE_TYPES.EMPLOYER) ? otherUserID : loggedInUser;

//        postController.checkIfUsersWorkedTogether(employerId, employeeId, new FirebaseCallback<Boolean>() {
//            @Override
//            public void onSuccess(Response<Boolean> response) {
//                if(response.data) {
//                    addToFavButton.setVisibility(View.VISIBLE);
//                    setupAddToFavouritesListener(otherUserID);
//                } else {
//                    addToFavButton.setVisibility(View.GONE);
//                }
//            }
//
//            @Override
//            public void onError(Response<Boolean> response) {}
//        });
    }
}
