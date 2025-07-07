package com.example.quickcash.activities;

import android.content.Context;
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
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.InputConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.lib.Logger;
import com.example.quickcash.utils.services.JobSearchRecycler;
import com.example.quickcash.utils.services.LocationServices;
import com.example.quickcash.utils.validation.SearchValidation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class JobSearch extends RunApp implements JobSearchRecycler.ItemClickListener {
    private Context viewContext;
    private PostController controller;
    private SearchValidation validator;
    private JobSearchRecycler recycler;
    private ArrayList<PostModel> postResults;

    private EditText searchBar;
    private ImageButton searchButton;
    private ImageButton filterMenu;
    private FrameLayout filterPopup;
    private Button filterButton;
    private Button clearButton;
    private TextView statusLabel;

    private Button favouriteEmployersButton;
    private Button favouriteJobTypesButton;
    private Spinner jobTypeFilter;
    private EditText minPay;
    private EditText maxPay;
    private EditText minDuration;
    private EditText maxDuration;
    private Spinner durationUnitsFilter;
    private Spinner urgencyFilter;
    private RecyclerView recyclerView;

    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.job_search);
        setViewCompat(this);

        viewContext = JobSearch.this;
        validator = new SearchValidation();
        postResults = new ArrayList<>();
        this.initializeUI();
        this.initializeSpinners();
        this.setUpListeners();

        boolean isDebug = getIntent().getBooleanExtra("DEBUG", true) && EnvironmentSettings.DEBUG;

        if (!isDebug) {
            Logger.debug(EnvironmentConstants.ESPRESSO_TAG, "Debugger is off");
            this.dependencyInjection();
        }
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
        favouriteJobTypesButton = findViewById(R.id.favJobTypesButton);
        jobTypeFilter = findViewById(R.id.jobTypeFilter);
        minPay = findViewById(R.id.minPay);
        maxPay = findViewById(R.id.maxPay);
        minDuration = findViewById(R.id.minDuration);
        maxDuration = findViewById(R.id.maxDuration);
        durationUnitsFilter = findViewById(R.id.durationUnits);
        urgencyFilter = findViewById(R.id.urgencyFilter);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
        recyclerView = findViewById(R.id.resultsRecyclerView);
    }

    private void initializeSpinners() {
        this.loadJobTypes();
        this.loadDurationUnits();
        this.loadUrgencyTypes();
    }

    private void loadJobTypes() {
        List<String> jobTypes = InputConstants.JOB_TYPES;
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, jobTypes);
        jobTypeFilter.setAdapter(adapter);
    }

    private void loadDurationUnits() {
        List<String> durationUnits = InputConstants.DURATION_UNITS;
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, durationUnits);
        durationUnitsFilter.setAdapter(adapter);
    }

    private void loadUrgencyTypes() {
        List<String> urgencyTypes = InputConstants.URGENCY_TYPES;
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, urgencyTypes);
        urgencyFilter.setAdapter(adapter);
    }

    private void setUpListeners() {
        homeButton.setOnClickListener(v -> {
            moveToDashboardActivity(viewContext);
        });

        profileButton.setOnClickListener(v -> {
            //moveToAccountSettingsActivity(viewContext);
        });

        postingsButton.setOnClickListener(v -> {
            moveToJobSearchActivity(viewContext);
        });

        searchButton.setOnClickListener(v -> {
            //searchOnClick();
        });

        filterMenu.setOnClickListener(v -> {
            filterPopupOnClick();
        });

        filterButton.setOnClickListener(v -> {
            filterOnClick();
        });

        clearButton.setOnClickListener(v -> {
            clearFilterOnClick();
        });

        favouriteEmployersButton.setOnClickListener(v -> {
            favEmployerOnClick();
        });

        favouriteJobTypesButton.setOnClickListener(v -> {
            favJobOnClick();
        });
    }

    //public void searchOnClick() {
        //FirebaseCallback<PostModel> firebaseResponse = new FirebaseCallback<PostModel>() {
           // @Override
            //public void onSuccess(Response<PostModel> response) {}

            //@Override
            //public void onError(Response<PostModel> response) {}
       // };

        //this.controller.
    //}

    public void filterPopupOnClick() {
        if (filterPopup.getVisibility() == View.GONE) {
            filterPopup.setVisibility(View.VISIBLE);
        } else {
            filterPopup.setVisibility(View.GONE);
        }
    }

    public void filterOnClick() {
        HashMap<String, Object> filters = new HashMap<>();

        String jobTypeInput = jobTypeFilter.getSelectedItem().toString().trim();
        String minPayInput = minPay.getText().toString().trim();
        String maxPayInput = maxPay.getText().toString().trim();
        String minDurationInput = minDuration.getText().toString().trim();
        String maxDurationInput = maxDuration.getText().toString().trim();
        String durationUnitsInput = durationUnitsFilter.getSelectedItem().toString().trim();
        String urgencyInput = urgencyFilter.getSelectedItem().toString().trim();

        if (validator.isValidJobType(jobTypeInput)) {
            filters.put(InputConstants.HASH_MAP_KEY.get(0), jobTypeInput);
            Logger.info("AAAAAAAAAAAAAAAAAAAAAAAAA", jobTypeInput);
        } else {
            filters.put(InputConstants.HASH_MAP_KEY.get(0), "");
        }

        int minPayInt;
        int maxPayInt;

        if (!minPayInput.isEmpty() && !maxPayInput.isEmpty()) {
            minPayInt = Integer.parseInt(minPayInput);
            maxPayInt = Integer.parseInt(maxPayInput);

            if (validator.isMinLessThanMax(minPayInt, maxPayInt)) {
                filters.put(InputConstants.HASH_MAP_KEY.get(1), minPayInt);
                filters.put(InputConstants.HASH_MAP_KEY.get(2), maxPayInt);
            } else {
                filters.put(InputConstants.HASH_MAP_KEY.get(1), maxPayInt);
                filters.put(InputConstants.HASH_MAP_KEY.get(2), minPayInt);
            }
        } else {
            if (!minPayInput.isEmpty()){
                minPayInt = Integer.parseInt(minPayInput);
            } else {
                minPayInt = -1;
            }

            if (!maxPayInput.isEmpty()){
                maxPayInt = Integer.parseInt(maxPayInput);
            } else {
                maxPayInt = -1;
            }

            filters.put(InputConstants.HASH_MAP_KEY.get(1), minPayInt);
            filters.put(InputConstants.HASH_MAP_KEY.get(2), maxPayInt);
        }

        int minDurationInt;
        int maxDurationInt;

        if (!minDurationInput.isEmpty() && !maxDurationInput.isEmpty()) {
            minDurationInt = Integer.parseInt(minDurationInput);
            maxDurationInt = Integer.parseInt(maxDurationInput);

            if (validator.isMinLessThanMax(minDurationInt, maxDurationInt)) {
                filters.put(InputConstants.HASH_MAP_KEY.get(3), minDurationInt);
                filters.put(InputConstants.HASH_MAP_KEY.get(4), maxDurationInt);
            } else {
                filters.put(InputConstants.HASH_MAP_KEY.get(3), maxDurationInt);
                filters.put(InputConstants.HASH_MAP_KEY.get(4), minDurationInt);
            }
        } else {
            if (!minDurationInput.isEmpty()){
                minDurationInt = Integer.parseInt(minDurationInput);
            } else {
                minDurationInt = -1;
            }

            if (!maxDurationInput.isEmpty()){
                maxDurationInt = Integer.parseInt(maxDurationInput);
            } else {
                maxDurationInt = -1;
            }

            filters.put(InputConstants.HASH_MAP_KEY.get(3), minDurationInt);
            filters.put(InputConstants.HASH_MAP_KEY.get(4), maxDurationInt);
        }

        filters.put(InputConstants.HASH_MAP_KEY.get(5), durationUnitsInput);

        if (validator.isValidUrgency(urgencyInput)) {
            filters.put(InputConstants.HASH_MAP_KEY.get(6), urgencyInput);
        } else {
            filters.put(InputConstants.HASH_MAP_KEY.get(6), "");
        }

        postResults.clear();
        List<PostModel> temp = controller.filter(filters);
        postResults.addAll(temp);
        recyclerFiller(postResults);
        filterPopup.setVisibility(View.GONE);
    }

    public void clearFilterOnClick() {
        jobTypeFilter.setSelection(0);
        minPay.setText("");
        maxPay.setText("");
        minDuration.setText("");
        maxDuration.setText("");
        durationUnitsFilter.setSelection(0);
        urgencyFilter.setSelection(0);
        postResults.clear();
        postResults.addAll(controller.openPosts);
        recyclerFiller(postResults);
        filterPopup.setVisibility(View.GONE);
    }

    public void favEmployerOnClick() {
        // filter logic...
        filterPopup.setVisibility(View.GONE);
    }

    public void favJobOnClick() {
        // filter logic...
        filterPopup.setVisibility(View.GONE);
    }

    public void onLoad() {
        FirebaseCallback<List<PostModel>> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<List<PostModel>> response) {
                controller.initializePostingLists();
                postResults.addAll(controller.openPosts);
                recyclerFiller(postResults);
            }

            @Override
            public void onError(Response<List<PostModel>> response) {}
        };

        this.controller.compilePostingsList(firebaseResponse);
    }

    private void recyclerFiller(ArrayList<PostModel> posts) {
        if (posts.isEmpty()) {
            statusLabel.setText(EnvironmentConstants.NO_POSTS_FOUND);
        } else {
            statusLabel.setText("");
            for (PostModel model : posts) {
                Logger.info("POSTS", model.title);
            }
            recycler = new JobSearchRecycler(viewContext, posts);
            LinearLayoutManager layoutManager = new LinearLayoutManager(viewContext);
            recyclerView.setLayoutManager(layoutManager);
            recyclerView.setAdapter(recycler);
        }
    }

    private void dependencyInjection() {
        // Should only be used in this class.
        this.controller = new PostController(this.authManager);
        onLoad();
    }

    public void dependencyInjection(PostController controller, LocationServices locationService) {
        // Allows mocked dependency for testing.
        this.controller = controller;
        this.locationService = locationService;
    }

    @Override
    public void onItemClick(View view, int position) {
        //PostModel selected = recycler.getPost(position);
        //showItemDetails(selected);
    }

    //protected void showItemDetails(PostModel selected) {
        //Intent detailIntent = new Intent(getBaseContext(), PostDetailsActivity.class);
        //detailIntent.putExtra("selectedItem", selected);
        //startActivity(detailIntent);
    //}
}
