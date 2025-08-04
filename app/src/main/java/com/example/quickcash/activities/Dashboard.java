package com.example.quickcash.activities;

import android.content.Context;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.Drawable;
import android.location.LocationManager;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.DashboardController;
import com.example.quickcash.controllers.NotificationsController;
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.NotificationModel;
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
import com.example.quickcash.utils.validation.DashboardValidation;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Dashboard extends RunApp {
    private Context viewContext;
    private DashboardController controller;
    private PostController postController;
    private UserController userController;
    private NotificationsController notificationsController;
    private DashboardValidation validator;

    private TextView accountName;
    private TextView userRating;
    private LinearLayout activePosts;
    private LinearLayout totalIncomeLayout;
    private TextView incomeAmount;
    private TextView activePostsEmpty;
    private TextView activeJobsEmpty;
    private TextView completedJobsEmpty;
    private ImageButton notificationButton;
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

        this.viewContext = Dashboard.this;
        this.validator = new DashboardValidation();
        this.initializeUI();
        this.setupListeners();

        boolean isDebug = getIntent().getBooleanExtra(EnvironmentConstants.DEBUG_TAG, true) && EnvironmentSettings.DEBUG;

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

    private void dependencyInjection() {
        // Used when regularly running app.
        this.controller = new DashboardController(this.authManager);
        this.postController = new PostController(this.authManager);
        this.notificationsController = new NotificationsController();
    }

    public void dependencyInjection(AuthManager authManager, PostController postController, DashboardController controller, NotificationsController notificationsController) {
        // Used when testing with mocks.
        this.authManager = authManager;
        this.controller = controller;
        this.postController = postController;
        this.notificationsController = notificationsController;
        onLoad();
    }

    private void initializeUI() {
        accountName = findViewById(R.id.accountName);
        userRating = findViewById(R.id.userRating);
        incomeAmount = findViewById(R.id.incomeAmount);
        activePosts = findViewById(R.id.activePosts);
        activePostsEmpty = findViewById(R.id.activePostsEmpty);
        activeJobsEmpty = findViewById(R.id.activeJobsEmpty);
        totalIncomeLayout = findViewById(R.id.totalIncomeContainer);
        completedJobsEmpty = findViewById(R.id.completedJobsEmpty);
        notificationButton = findViewById(R.id.notificationButton);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
        activePostsContent = findViewById(R.id.activePostsRecyclerView);
        activeJobsContent = findViewById(R.id.activeJobsRecyclerView);
        completedJobsContent = findViewById(R.id.completedJobsRecyclerView);
    }

    private void setupListeners() {
        notificationButton.setOnClickListener(v -> moveToNotificationsActivity(viewContext));
        homeButton.setOnClickListener(v -> moveToDashboardActivity(viewContext));
        profileButton.setOnClickListener(v -> moveToAccountSettingsActivity(viewContext));
        postingsButton.setOnClickListener(v -> {
            if (controller.getCurrentUser().linkedPayPal) {
                if (controller.getUserRole().equals(FieldConstants.ROLE_TYPES.EMPLOYEE)) moveToJobSearchActivity(viewContext);
                if (controller.getUserRole().equals(FieldConstants.ROLE_TYPES.EMPLOYER)) moveToJobPostActivity(viewContext);
            } else {
                Toast.makeText(this, EnvironmentConstants.PAYPAL_NOT_LINKED, Toast.LENGTH_SHORT).show();
            }
        });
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
        boolean isEmployer = userRole.equals(FieldConstants.ROLE_TYPES.EMPLOYER);
        postingsButton.setImageResource(isEmployer ? R.drawable.create_post_button : R.drawable.postings_button);
        totalIncomeLayout.setVisibility(isEmployer ? View.GONE : View.VISIBLE);
        if (!isEmployer) incomeAmount.setText(String.format("$%.2f", authManager.getUserModel().totalIncome));
        if (activePosts != null) activePosts.setVisibility(isEmployer ? View.VISIBLE : View.GONE);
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
                    pay.setText("$" + post.pay);
                    duration.setText(post.duration + " " + post.durationUnit);
                    urgency.setText(post.urgency);

                    itemView.setOnClickListener(v -> showItemDetails(viewContext, post));
                }
        );

        recyclerView.setAdapter(adapter);
        adapter.notifyDataSetChanged();
    }

    private void loadEmployerPosts () {
        List<PostModel> posts = postController.allPosts;
        Map<String, Object> filters = new HashMap<>();

        filters.put(FieldConstants.PostModelAttributes.EMPLOYER_ID, this.authManager.getUID());
        filters.put(FieldConstants.PostModelAttributes.ACCEPTED, false);
        filters.put(FieldConstants.PostModelAttributes.COMPLETED, false);
        filters.put(FieldConstants.PostModelAttributes.DELETED, false);
        List<PostModel> activePostsList = postController.dynamicFiltering(filters, posts);

        filters.put(FieldConstants.PostModelAttributes.ACCEPTED, true);
        filters.put(FieldConstants.PostModelAttributes.COMPLETED, false);
        filters.put(FieldConstants.PostModelAttributes.DELETED, false);
        List<PostModel> currentlyRunningJobsList = postController.dynamicFiltering(filters, posts);

        filters.put(FieldConstants.PostModelAttributes.COMPLETED, true);
        List<PostModel> completedJobsList = postController.dynamicFiltering(filters, posts);

        if (!activePostsList.isEmpty()) viewRecyclerPopulator(activePostsContent, activePostsEmpty, activePostsList);
        if (!currentlyRunningJobsList.isEmpty()) viewRecyclerPopulator(activeJobsContent, activeJobsEmpty, currentlyRunningJobsList);
        if (!completedJobsList.isEmpty()) viewRecyclerPopulator(completedJobsContent, completedJobsEmpty, completedJobsList);
    }

    private void loadEmployeePosts () {
        List<PostModel> posts = postController.allPosts;
        Map<String, Object> filters = new HashMap<>();

        filters.put(FieldConstants.PostModelAttributes.EMPLOYEE_ID, this.authManager.getUID());
        filters.put(FieldConstants.PostModelAttributes.ACCEPTED, true);
        filters.put(FieldConstants.PostModelAttributes.COMPLETED, false);
        filters.put(FieldConstants.PostModelAttributes.DELETED, false);
        List<PostModel> currentlyRunningJobsList = postController.dynamicFiltering(filters, posts);

        filters.put(FieldConstants.PostModelAttributes.COMPLETED, true);
        List<PostModel> completedJobsList = postController.dynamicFiltering(filters, posts);

        if (!currentlyRunningJobsList.isEmpty()) viewRecyclerPopulator(activeJobsContent, activeJobsEmpty, currentlyRunningJobsList);
        if (!completedJobsList.isEmpty()) viewRecyclerPopulator(completedJobsContent, completedJobsEmpty, completedJobsList);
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

    public void onLoad() {
        FirebaseCallback<UserModel> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<UserModel> response) {
                UserModel user = response.data;
                user.setAuthManager(authManager);
                controller.setCurrentUser(user);
                authManager.setUserModel(user);
                userController = new UserController(authManager);
                userController.setUserCoordinates(viewContext, (LocationManager) getSystemService(Context.LOCATION_SERVICE), user.getUID());

                if (accountName != null) accountName.setText(controller.getUserName());
                userRating.setText(user.getPercentPositive());
                dashboardSwitcher();
                loadNotifications();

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

        controller.getUser(firebaseResponse);
    }
}
