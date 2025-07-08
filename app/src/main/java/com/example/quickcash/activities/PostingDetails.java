package com.example.quickcash.activities;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;

import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.lib.Logger;
import com.example.quickcash.utils.validation.PostingDetailsValidation;

/**
 * Activity to display details of a PostModel and allow completing or deleting based on role and status.
 */
public class PostingDetails extends RunApp {
    private Context viewContext;
    private PostModel post;
    private PostingDetailsValidation validator;
    private boolean isEmployer;

    // UI components
    private TextView jobTitle;
    private TextView description;
    private TextView categoryTag;
    private TextView expireTag;
    private TextView priorityTag;
    private TextView postedByValue;
    private TextView locationValue;
    private TextView rateValue;
    private TextView startDateValue;
    private TextView durationValue;
    private Button acceptButton;
    private Button deleteButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.posting_details);
        setViewCompat(this);

        this.viewContext = PostingDetails.this;

        this.initializeUI();
        this.setupListeners();

        boolean isDebug = getIntent().getBooleanExtra("DEBUG", true) && EnvironmentSettings.DEBUG;

        if (!isDebug) {
            Logger.debug(EnvironmentConstants.ESPRESSO_TAG, "Debugger is off");
            this.dependencyInjection();
        }
    }

    private PostModel getSelectedPost() {
        return this.getIntent().getSerializableExtra("post", PostModel.class);
    }

    private boolean getUserRole() {
        return this.getIntent().getBooleanExtra("isEmployer", false);
    }

    private void dependencyInjection () {
        this.validator = new PostingDetailsValidation();

        if (getIntent() != null && getIntent().hasExtra("post")) {
            this.post = getSelectedPost();
            this.isEmployer = getUserRole();
            this.displayPostDetails();
        }
    }

    public void dependencyInjection (PostModel post, boolean isEmployer) {
        this.validator = new PostingDetailsValidation();
        this.post = post;
        this.isEmployer = isEmployer;
        this.displayPostDetails();
    }

    private void setupListeners() {
        acceptButton.setOnClickListener(v -> onClickAccept());
        deleteButton.setOnClickListener(v -> onClickDelete());
    }

    public void initializeUI() {
        // bind UI
        jobTitle = findViewById(R.id.jobTitle);
        description = findViewById(R.id.description);
        categoryTag = findViewById(R.id.categoryTag);
        expireTag = findViewById(R.id.expireTag);
        priorityTag = findViewById(R.id.priorityTag);
        postedByValue = findViewById(R.id.postedByValue);
        locationValue = findViewById(R.id.locationValue);
        rateValue = findViewById(R.id.rateValue);
        startDateValue = findViewById(R.id.startDateValue);
        durationValue = findViewById(R.id.durationValue);
        acceptButton = findViewById(R.id.acceptButton);
        deleteButton = findViewById(R.id.deleteButton);
    }

    public void displayPostDetails() {
        // fill in fields
        jobTitle.setText(post.title);
        description.setText(post.description);
        categoryTag.setText(post.category);
        expireTag.setText("Expires in " + post.startDate);
        priorityTag.setText(post.urgency + " Priority");
        postedByValue.setText(post.id.employerId);
        locationValue.setText(post.address);
        rateValue.setText(
                post.rate.equalsIgnoreCase("Hourly") ?
                        "$" + post.pay + "/hr" : post.pay + " (fixed)"
        );
        startDateValue.setText(post.startDate);
        durationValue.setText(post.duration + " " + post.durationUnit);

        boolean deleteButtonVisible = validator.showDeleteButton(post, isEmployer);
        boolean acceptButtonVisible = validator.showAcceptButton(post, isEmployer);
        // determine button visibility
        acceptButton.setVisibility(acceptButtonVisible ? View.VISIBLE : View.GONE);
        deleteButton.setVisibility(deleteButtonVisible ? View.VISIBLE : View.GONE);
    }

    public void onClickAccept() {
        FirebaseCallback<PostModel> firebaseResponse = new FirebaseCallback<>() {
            @Override public void onSuccess(Response<PostModel> resp) {
                Toast.makeText(PostingDetails.this,
                        "Job marked accepted", Toast.LENGTH_SHORT).show();
                moveToDashboardActivity(viewContext);
            }
            @Override public void onError(Response<PostModel> resp) {
                Toast.makeText(PostingDetails.this,
                        "Failed accepting job", Toast.LENGTH_SHORT).show();
            }
        };

        post.updateCompletionStatus(firebaseResponse, post.id.postId, true);
    }

    public void onClickDelete() {
        FirebaseCallback<PostModel> firebaseResponse = new FirebaseCallback<>() {
            @Override public void onSuccess(Response<PostModel> resp) {
                Toast.makeText(PostingDetails.this,
                        "Job deleted", Toast.LENGTH_SHORT).show();
                moveToDashboardActivity(viewContext);
            }
            @Override public void onError(Response<PostModel> resp) {
                Toast.makeText(PostingDetails.this,
                        "Failed deleting job", Toast.LENGTH_SHORT).show();
            }
        };

        post.updateDeletedStatus(firebaseResponse, post.id.postId, true);
    }
}
