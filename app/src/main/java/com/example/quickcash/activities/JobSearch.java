package com.example.quickcash.activities;

import android.content.Context;
import android.location.Address;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.FavouriteController;
import com.example.quickcash.controllers.NotificationsController;
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.models.FavouriteModel;
import com.example.quickcash.models.NotificationModel;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.PreferenceModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.lib.GenericAdapter;
import com.example.quickcash.utils.lib.Logger;
import com.example.quickcash.utils.services.LocationServices;
import com.example.quickcash.utils.validation.SearchValidation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class JobSearch extends RunApp {
    private Context viewContext;
    private PostController controller;
    private NotificationsController notificationsController;
    private FavouriteController favouriteController;
    private SearchValidation validator;
    private ArrayList<PostModel> postResults;
    private GenericAdapter<PostModel> adapter;

    private PreferenceModel preferencePuller;

    private EditText searchBar;
    private ImageButton notificationButton;
    private ImageButton searchButton;
    private ImageButton filterMenu;
    private FrameLayout filterPopup;
    private Button filterButton;
    private Button clearButton;
    private TextView statusLabel;

    private Button favouriteEmployersButton;
    private Button favouriteJobCategoriesButton;
    private Spinner jobCategoryFilter;
    private EditText minPay;
    private EditText maxPay;
    private EditText minDuration;
    private EditText maxDuration;
    private EditText radius;
    private Spinner durationUnitsFilter;
    private RecyclerView recyclerView;

    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.job_search);
        setViewCompat(this);
        initLocationServices(this);

        this.viewContext = JobSearch.this;
        this.preferencePuller = new PreferenceModel();
        this.notificationsController = new NotificationsController();
        this.validator = new SearchValidation();
        this.postResults = new ArrayList<>();
        this.initializeUI();
        this.initializeSpinners();
        this.setUpListeners();

        boolean isDebug = getIntent().getBooleanExtra(EnvironmentConstants.DEBUG_TAG, true) && EnvironmentSettings.DEBUG;

        if (!isDebug) {
            Logger.debug(EnvironmentConstants.ESPRESSO_TAG, "Debugger is off");
            this.dependencyInjection();
        }
    }

    private void dependencyInjection() {
        // Used when regularly running app.
        this.controller = new PostController(this.authManager);
        this.favouriteController = new FavouriteController(this.authManager);
        locationService.getCurrentUserLocation(new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<Location> response) {}

            @Override
            public void onError(Response<Location> response) {}
        });

        onLoad();
        loadNotifications();
    }

    public void dependencyInjection(PostController controller, LocationServices locationService) {
        // Used when testing with mocks.
        this.controller = controller;
        this.locationService = locationService;
    }

    private void initializeUI() {
        searchBar = findViewById(R.id.searchBar);
        searchButton = findViewById(R.id.searchButton);
        filterMenu = findViewById(R.id.filterMenu);
        filterPopup = findViewById(R.id.filterPopup);
        filterButton = findViewById(R.id.filterButton);
        clearButton = findViewById(R.id.clearFilterButton);
        statusLabel = findViewById(R.id.statusLabel);
        favouriteEmployersButton = findViewById(R.id.favEmployersButton);
        favouriteJobCategoriesButton = findViewById(R.id.favJobCategoriesButton);
        jobCategoryFilter = findViewById(R.id.jobCategoryFilter);
        minPay = findViewById(R.id.minPay);
        maxPay = findViewById(R.id.maxPay);
        minDuration = findViewById(R.id.minDuration);
        maxDuration = findViewById(R.id.maxDuration);
        radius = findViewById(R.id.filterRadius);
        durationUnitsFilter = findViewById(R.id.durationUnits);
        notificationButton = findViewById(R.id.notificationButton);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
        recyclerView = findViewById(R.id.resultsRecyclerView);
    }

    private void initializeSpinners() {
        this.loadJobTypes();
        this.loadDurationUnits();
    }

    private void loadJobTypes() {
        List<String> jobTypes = FieldConstants.JOB_CATEGORIES.JOB_CATEGORIES_LIST;
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, jobTypes);
        jobCategoryFilter.setAdapter(adapter);
    }

    private void loadDurationUnits() {
        List<String> durationUnits = FieldConstants.DURATION_UNITS.DURATION_UNITS_LIST;
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, durationUnits);
        durationUnitsFilter.setAdapter(adapter);
    }

    private void setUpListeners() {
        notificationButton.setOnClickListener(v -> moveToNotificationsActivity(viewContext));
        homeButton.setOnClickListener(v -> moveToDashboardActivity(viewContext));
        profileButton.setOnClickListener(v -> moveToAccountSettingsActivity(viewContext));
        postingsButton.setOnClickListener(v -> moveToJobSearchActivity(viewContext));
        searchButton.setOnClickListener(v -> searchOnClick());
        filterMenu.setOnClickListener(v -> filterPopupOnClick());
        filterButton.setOnClickListener(v -> filterOnClick());
        clearButton.setOnClickListener(v -> clearFilterOnClick());
        favouriteEmployersButton.setOnClickListener(v -> favEmployerOnClick());
        favouriteJobCategoriesButton.setOnClickListener(v -> favJobOnClick());
    }

    public void searchOnClick() {
        String searchInputs = searchBar.getText().toString().trim();
        postResults.clear();
        List<PostModel> temp = controller.search(searchInputs);
        postResults.addAll(temp);
        viewRecyclerPopulator(postResults);
        searchBar.clearFocus();
    }

    public void filterPopupOnClick() {
        if (filterPopup.getVisibility() == View.GONE) filterPopup.setVisibility(View.VISIBLE);
        else filterPopup.setVisibility(View.GONE);
    }

    public void filterOnClick() {
        HashMap<String, Object> filters = new HashMap<>();

        String jobTypeInput = jobCategoryFilter.getSelectedItem().toString().trim();
        String minPayInput = minPay.getText().toString().trim();
        String maxPayInput = maxPay.getText().toString().trim();
        String minDurationInput = minDuration.getText().toString().trim();
        String maxDurationInput = maxDuration.getText().toString().trim();
        String durationUnitsInput = durationUnitsFilter.getSelectedItem().toString().trim();
        String radiusStr = radius.getText().toString().trim();

        if (validator.isValidJobType(jobTypeInput)) filters.put(FieldConstants.FILTER_KEYS.JOB_CATEGORY, jobTypeInput);
        else filters.put(FieldConstants.FILTER_KEYS.JOB_CATEGORY, "");

        buildMinMaxFilter(minPayInput, maxPayInput, filters, 1, 2);
        buildMinMaxFilter(minDurationInput, maxDurationInput, filters, 3, 4);
        filters.put(FieldConstants.FILTER_KEYS.DURATION_UNITS, durationUnitsInput);

        if (!radiusStr.isEmpty()) {
            try {
                double radius = Double.parseDouble(radiusStr);
                double userLat = locationService.getUserLatitude();
                double userLon = locationService.getUserLongitude();
                filters.put(FieldConstants.FILTER_KEYS.USER_LONGITUDE, userLon);
                filters.put(FieldConstants.FILTER_KEYS.USER_LATITUDE, userLat);
                filters.put(FieldConstants.FILTER_KEYS.RADIUS, radius);
            } catch (NumberFormatException e) {
                Logger.error("JOB_SEARCH", "Number Format Exception");
                return;
            }
        } else {
            filters.put(FieldConstants.FILTER_KEYS.USER_LONGITUDE, 0.0);
            filters.put(FieldConstants.FILTER_KEYS.USER_LATITUDE, 0.0);
            filters.put(FieldConstants.FILTER_KEYS.RADIUS, 0.0);
        }

        postResults.clear();
        List<PostModel> temp = controller.filter(filters);
        postResults.addAll(temp);
        viewRecyclerPopulator(postResults);
        filterPopup.setVisibility(View.GONE);
    }

    private void buildMinMaxFilter(String minInput, String maxInput, HashMap<String, Object> filters, int minFilterKey, int maxFilterKey) {
        int minInt;
        int maxInt;

        if (!minInput.isEmpty() && !maxInput.isEmpty()) {
            minInt = Integer.parseInt(minInput);
            maxInt = Integer.parseInt(maxInput);

            if (validator.isMinLessThanMax(minInt, maxInt)) {
                filters.put(FieldConstants.FILTER_KEYS.FILTER_KEYS_LIST.get(minFilterKey), minInt);
                filters.put(FieldConstants.FILTER_KEYS.FILTER_KEYS_LIST.get(maxFilterKey), maxInt);
            } else {
                filters.put(FieldConstants.FILTER_KEYS.FILTER_KEYS_LIST.get(minFilterKey), maxInt);
                filters.put(FieldConstants.FILTER_KEYS.FILTER_KEYS_LIST.get(maxFilterKey), minInt);
            }
        } else {
            if (!minInput.isEmpty())minInt = Integer.parseInt(minInput);
            else minInt = -1;

            if (!maxInput.isEmpty())maxInt = Integer.parseInt(maxInput);
            else maxInt = -1;

            filters.put(FieldConstants.FILTER_KEYS.FILTER_KEYS_LIST.get(minFilterKey), minInt);
            filters.put(FieldConstants.FILTER_KEYS.FILTER_KEYS_LIST.get(maxFilterKey), maxInt);
        }
    }

    public void clearFilterOnClick() {
        jobCategoryFilter.setSelection(0);
        minPay.setText("");
        maxPay.setText("");
        minDuration.setText("");
        maxDuration.setText("");
        durationUnitsFilter.setSelection(0);
        postResults.clear();
        postResults.addAll(controller.openPosts);
        viewRecyclerPopulator(postResults);
        filterPopup.setVisibility(View.GONE);
    }

    public void favEmployerOnClick() {
        filterPopup.setVisibility(View.GONE);
        FirebaseCallback<FavouriteModel> firebaseCallback = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<FavouriteModel> response) {
                FavouriteModel model = response.data;
                List<PostModel> resultsPosts = controller.filterByEmployers(model.favouriteUsers, controller.openPosts);

                postResults.clear();
                postResults.addAll(resultsPosts);
                viewRecyclerPopulator(postResults);
            }

            @Override
            public void onError(Response<FavouriteModel> response) {}
        };

        favouriteController.getFavourites(firebaseCallback, authManager.getUID());
    }

    public void favJobOnClick() {
        filterPopup.setVisibility(View.GONE);

        FirebaseCallback<PreferenceModel> firebaseCallback = new FirebaseCallback<>() {

            @Override
            public void onSuccess(Response<PreferenceModel> response) {
                PreferenceModel model = response.data;
                List<PostModel> resultsPosts = controller.filterByCategory(model.preferredCategories, controller.openPosts);

                postResults.clear();
                postResults.addAll(resultsPosts);
                viewRecyclerPopulator(postResults);
            }

            @Override
            public void onError(Response<PreferenceModel> response) {

            }
        };

        preferencePuller.getPreferencesByUserId(this.authManager.getUID(), firebaseCallback);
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
        FirebaseCallback<List<PostModel>> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<List<PostModel>> response) {
                controller.initializePostingLists();
                postResults.addAll(controller.openPosts);

                if (!postResults.isEmpty()) {
                    statusLabel.setVisibility(View.GONE);
                    viewRecyclerPopulator(postResults);
                }
            }

            @Override
            public void onError(Response<List<PostModel>> response) {}
        };

        this.controller.compilePostingsList(firebaseResponse);
    }

    private void viewRecyclerPopulator(List<PostModel> posts) {
        if (posts.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            statusLabel.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            statusLabel.setVisibility(View.GONE);

            recyclerView.setLayoutManager(new LinearLayoutManager(this));

             adapter = new GenericAdapter<>(
                    postResults,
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

        adapter.notifyDataSetChanged();
    }
}
