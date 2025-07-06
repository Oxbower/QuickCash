package com.example.quickcash.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;

import com.example.quickcash.utils.validation.PostValidation;
import com.example.quickcash.utils.validation.PostingDetailsValidation;

/**
 * Activity to display details of a PostModel and allow completing or deleting based on role and status.
 */
public class PostingDetails extends RunApp {
    private PostModel post;
    private PostValidation validator;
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
    private Button completeButton;
    private Button deleteButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.posting_details);
        setViewCompat(this);

        // bind UI
        jobTitle       = findViewById(R.id.jobTitle);
        description    = findViewById(R.id.description);
        categoryTag    = findViewById(R.id.categoryTag);
        expireTag      = findViewById(R.id.expireTag);
        priorityTag    = findViewById(R.id.priorityTag);
        postedByValue  = findViewById(R.id.postedByValue);
        locationValue  = findViewById(R.id.LocationValue);
        rateValue      = findViewById(R.id.rateValue);
        startDateValue = findViewById(R.id.StartDateValue);
        durationValue  = findViewById(R.id.durationValue);
        completeButton = findViewById(R.id.complete_button);
        deleteButton   = findViewById(R.id.delete_button);

        // default validation
        validator = new PostValidation();

        // inject test or real data
        Intent intent = getIntent();
        isEmployer = intent.getBooleanExtra("isEmployer", false);
        String posterId = intent.getStringExtra("posterId");
        String postId   = intent.getStringExtra("postId");
        boolean testMode = intent.getBooleanExtra("testMode", false);


        if (!testMode) {
            post = new PostModel();
            post.setAuthManager(authManager);
            post.id = post.new UniqueID(posterId, postId);

            post.readDocument(new FirebaseCallback<PostModel>() {
                @Override
                public void onSuccess(Response<PostModel> response) {
                    post = response.data;
                    renderUI();
                }

                @Override
                public void onError(Response<PostModel> response) {
                    Toast.makeText(PostingDetails.this,
                            EnvironmentConstants.FAILED_SHOW_POSTING,
                            Toast.LENGTH_SHORT).show();
                    finish();
                }
            }, PostModel.class);
        }
        // set button listeners
        completeButton.setOnClickListener(v -> handleCompletePressed());
        deleteButton  .setOnClickListener(v -> handleDeletePressed());
    }

    /**
     * Render UI elements and button visibility based on post state and role.
     */
    public void renderUI() {
        // fill in fields
        jobTitle.setText(post.title);
        description.setText(post.description);
        categoryTag.setText(post.category);
        expireTag.setText("Expires in " + post.startDate);
        priorityTag.setText(post.urgency + " Priority");
        postedByValue.setText(post.id.posterId);
        locationValue.setText(post.address);
        rateValue.setText(
                post.rate.equalsIgnoreCase("Hourly") ?
                        "$" + post.pay + "/hr" : post.pay + " (fixed)"
        );
        startDateValue.setText(post.startDate);
        durationValue.setText(post.duration + " " + post.durationUnit);

        // determine button visibility
        boolean showComplete = PostingDetailsValidation.shouldShowCompleteButton(post, isEmployer);
        boolean showDelete   = PostingDetailsValidation.shouldShowDeleteButton(post, isEmployer);

        completeButton.setVisibility(showComplete ? View.VISIBLE : View.GONE);
        deleteButton  .setVisibility(showDelete   ? View.VISIBLE : View.GONE);
    }

    /**
     * Handle Complete button click
     */
    public void handleCompletePressed() {
        post.updateCompletionStatus(new FirebaseCallback<Void>() {
            @Override public void onSuccess(Response<Void> resp) {
                Toast.makeText(PostingDetails.this,
                        "Job marked completed", Toast.LENGTH_SHORT).show();
                navigateBack();
            }
            @Override public void onError(Response<Void> resp) {
                Toast.makeText(PostingDetails.this,
                        "Failed to complete job", Toast.LENGTH_SHORT).show();
            }
        }, post.id.postId, true);
    }

    /**
     * Handle Delete button click
     */
    public void handleDeletePressed() {
        post.updateDeletedStatus(new FirebaseCallback<Void>() {
            @Override public void onSuccess(Response<Void> resp) {
                Toast.makeText(PostingDetails.this,
                        "Job deleted", Toast.LENGTH_SHORT).show();
                navigateBack();
            }
            @Override public void onError(Response<Void> resp) {
                Toast.makeText(PostingDetails.this,
                        "Failed to delete job", Toast.LENGTH_SHORT).show();
            }
        }, post.id.postId, true);
    }

    /**
     * Injectable for testing
     */
    public void setMockPostModel(PostModel mockPost) {
        this.post = mockPost;
        renderUI();
    }

    /**
     * Injectable for testing
     */
    public void setMockUserModel(UserModel mockUser) {
        this.isEmployer = mockUser.role != null &&
                mockUser.role.equalsIgnoreCase("employer");
        renderUI();
    }

    /**
     * Navigate back to Dashboard
     */
    private void navigateBack() {
        Intent i = new Intent(this, Dashboard.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(i);
        finish();
    }

}
