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
import com.example.quickcash.utils.lib.GenericAdapter;
import com.example.quickcash.utils.lib.Logger;

import java.util.ArrayList;
import java.util.List;

public class PublicProfile extends RunApp {
    private Context viewContext;
    private DashboardController controller;
    private PostController postController;
    private FavouriteController favouriteController;
    private UserModel user;

    private RecyclerView recyclerView;
    private TextView accountName;
    private TextView userRating;
    private LinearLayout totalIncomeLayout;
    private TextView incomeAmount;
    private TextView postsTitle;
    private TextView completedJobsEmpty;
    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;
    private Button addToFavButton;
    private TextView statusLabel;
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
            this.dependencyInjection();
            this.setupListeners();
            this.onLoad();
        }
    }

    private void dependencyInjection() {
        // Used when regularly running app.
        this.controller = new DashboardController(this.authManager);
        this.postController = new PostController(this.authManager);
        this.favouriteController = new FavouriteController(this.authManager);
        this.user = new UserModel();
    }

    public void dependencyInjection(AuthManager authManager, FavouriteController favouriteController, PostController postController, DashboardController controller, String otherUserID, UserModel user) {
        // Used when testing with mocks.
        this.authManager = authManager;
        this.controller = controller;
        this.postController = postController;
        this.favouriteController = favouriteController;
        this.otherUserID = otherUserID;
        this.user = user;
        setupListeners();
        onLoad();
    }

    private void initializeUI() {
        accountName = findViewById(R.id.accountName);
        userRating = findViewById(R.id.userRating);
        incomeAmount = findViewById(R.id.incomeAmount);
        totalIncomeLayout = findViewById(R.id.totalIncomeContainer);
        postsTitle = findViewById(R.id.pastJobsTitle);
        completedJobsEmpty = findViewById(R.id.pastJobsEmpty);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
        addToFavButton = findViewById(R.id.addFavouritesButton);
        statusLabel = findViewById(R.id.statusLabel);
        recyclerView = findViewById(R.id.pastJobsRecyclerView);
    }

    private void setupListeners() {
        homeButton.setOnClickListener(v -> moveToDashboardActivity(viewContext));
        profileButton.setOnClickListener(v -> moveToAccountSettingsActivity(viewContext));
        postingsButton.setOnClickListener(v -> {
            if (authManager.getUserModel().role.equals(FieldConstants.ROLE_TYPES.EMPLOYEE)) moveToJobSearchActivity(viewContext);
            if (authManager.getUserModel().role.equals(FieldConstants.ROLE_TYPES.EMPLOYER)) moveToJobPostActivity(viewContext);
        });
        addToFavButton.setOnClickListener(v -> setupAddToFavouritesListener(otherUserID));
    }

    private void setupAddToFavouritesListener(String otherUserID) {
            favouriteController.addToFavourites(otherUserID, new FirebaseCallback<>() {
                @Override
                public void onSuccess(Response<FavouriteModel> response) {
                    addToFavButton.setEnabled(false);
                    String currentUserRole = authManager.getUserModel().role;
                    String message = currentUserRole.equals(FieldConstants.ROLE_TYPES.EMPLOYER) ?
                            EnvironmentConstants.EMPLOYER_ADDED_TO_FAVOURITES :
                            EnvironmentConstants.EMPLOYEE_ADDED_TO_FAVOURITES;
                    statusLabel.setText(message);
                    statusLabel.setVisibility(View.VISIBLE);
                }

                @Override
                public void onError(Response<FavouriteModel> response) {
                    statusLabel.setText(EnvironmentConstants.FAILED_TO_ADD_TO_FAVOURITES);
                    statusLabel.setVisibility(View.VISIBLE);
                }
            });
    }

    public void profileSwitcher() {
        String userRole = controller.getUserRole();
        boolean isEmployer = userRole.equals(FieldConstants.ROLE_TYPES.EMPLOYER);
        postingsButton.setImageResource(isEmployer ? R.drawable.postings_button : R.drawable.create_post_button);
        totalIncomeLayout.setVisibility(isEmployer ? View.GONE : View.VISIBLE);
        if (!isEmployer) incomeAmount.setText(String.format("$%.2f", controller.getIncome()));
    }

    private void viewRecyclerPopulator(RecyclerView recyclerView, TextView viewMessage, List<PostModel> posts) {
        if (posts.isEmpty()) return;
        viewMessage.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);

        recyclerView.setLayoutManager(new LinearLayoutManager(viewContext));

        GenericAdapter<PostModel> adapter = new GenericAdapter<>(
                posts,
                R.layout.job_fragment,
                (itemView, post, pos) -> {
                    TextView title = itemView.findViewById(R.id.postTitle);
                    TextView employerName = itemView.findViewById(R.id.employerName);
                    TextView jobType = itemView.findViewById(R.id.jobType);
                    TextView startDate = itemView.findViewById(R.id.startDate);
                    TextView pay = itemView.findViewById(R.id.pay);
                    TextView duration = itemView.findViewById(R.id.duration);
                    TextView urgency = itemView.findViewById(R.id.urgency);

                    title.setText(post.title);
                    employerName.setText(post.employerName);
                    jobType.setText(post.category);
                    startDate.setText(post.startDate);
                    pay.setText(post.pay);
                    duration.setText(post.duration);
                    urgency.setText(post.urgency);

                    itemView.setOnClickListener(v -> showItemDetails(viewContext, post));
                }
        );

        recyclerView.setAdapter(adapter);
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
                profileSwitcher();
                addToFavouriteHandler(otherUserID);

                FirebaseCallback<List<PostModel>> postCallback = new FirebaseCallback<>() {
                    @Override
                    public void onSuccess(Response<List<PostModel>> response) {
                        viewRecyclerPopulator(recyclerView, completedJobsEmpty, response.data);
                    }

                    @Override
                    public void onError(Response<List<PostModel>> response) {}
                };

                if (user.role.equals(FieldConstants.ROLE_TYPES.EMPLOYER)) postController.getPostByPoster(otherUserID, postCallback);
                else postController.getCompletedJobsByEmployee(otherUserID, postCallback);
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

    public void addToFavouriteHandler(String otherUserID) {
        addToFavButton.setVisibility(View.VISIBLE);
        FirebaseCallback<FavouriteModel> callback = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<FavouriteModel> response) {
                FavouriteModel fav = response.data;
                if (fav.favouriteUsers.contains(otherUserID)) addToFavButton.setVisibility(View.GONE);
            }

            @Override
            public void onError(Response<FavouriteModel> response) {}
        };

        //collects this users favourite users
        favouriteController.getFavourites(callback, authManager.getUID());
    }
}
