package com.example.quickcash.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.lib.Logger;
import com.example.quickcash.utils.validation.PostingDetailsValidation;
import com.paypal.android.sdk.payments.PayPalPayment;
import com.paypal.android.sdk.payments.PayPalService;
import com.paypal.android.sdk.payments.PaymentActivity;

import java.math.BigDecimal;


import java.util.ArrayList;
import java.util.List;

public class PostDetails extends RunApp {
    private Context viewContext;
    private PostModel post;
    private PostingDetailsValidation validator;
    private boolean isEmployer;
    private String otherUserId;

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
    private Button completeButton;
    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;
    private LinearLayout ratingFragment;
    private TextView ratingHeading;
    private Button positiveButton;
    private Button negativeButton;
    private Button positiveRating;
    private Button negativeRating;
    private EditText enterAmount;
    private TextView paymentStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.posting_details);
        setViewCompat(this);

        this.viewContext = PostDetails.this;
        this.initializeUI();

        boolean isDebug = getIntent().getBooleanExtra(EnvironmentConstants.DEBUG_TAG, true) && EnvironmentSettings.DEBUG;

        if (!isDebug) {
            Logger.debug(EnvironmentConstants.ESPRESSO_TAG, "Debugger is off");
            this.dependencyInjection();
            this.setupListeners();
        }
    }

    private void dependencyInjection () {
        // Used when regularly running app.
        this.validator = new PostingDetailsValidation();

        if (getIntent() != null && getIntent().hasExtra("post")) {
            this.post = getSelectedPost();
            this.isEmployer = getUserRole();
            this.displayPostDetails();
        }
    }

    public void dependencyInjection (PostModel post, boolean isEmployer) {
        // Used when testing with mocks.
        this.validator = new PostingDetailsValidation();
        this.post = post;
        this.isEmployer = isEmployer;
        this.setupListeners();
        this.displayPostDetails();
    }

    public void initializeUI() {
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
        completeButton = findViewById(R.id.completedButton);
        ratingFragment = findViewById(R.id.ratingFragment);
        ratingHeading = findViewById(R.id.ratingHeading);
        positiveButton = findViewById(R.id.positiveButton);
        negativeButton = findViewById(R.id.negativeButton);
        positiveRating = findViewById(R.id.positiveRating);
        negativeRating = findViewById(R.id.negativeRating);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
    }

    private void setupListeners() {
        if (post.completed) {
            positiveButton.setOnClickListener(v -> onClickPositiveRating());
            negativeButton.setOnClickListener(v -> onClickNegativeRating());
        } else {
            acceptButton.setOnClickListener(v -> onClickAccept());
            deleteButton.setOnClickListener(v -> onClickDelete());
            completeButton.setOnClickListener(v -> onClickComplete());
        }
        homeButton.setOnClickListener(v -> moveToDashboardActivity(viewContext));
        profileButton.setOnClickListener(v -> moveToAccountSettingsActivity(viewContext));
        if (isEmployer) postingsButton.setOnClickListener(v -> moveToJobPostActivity(viewContext));
        else postingsButton.setOnClickListener(v -> moveToJobSearchActivity(viewContext));
    }

    private PostModel getSelectedPost() {
        return this.getIntent().getSerializableExtra("post", PostModel.class);
    }

    private boolean getUserRole() {
        return this.authManager.getUserModel().role.equals(FieldConstants.ROLE_TYPES.EMPLOYER);
    }

    public void displayPostDetails() {
        postingsButton.setImageResource(isEmployer ? R.drawable.create_post_button : R.drawable.postings_button);
        jobTitle.setText(post.title);
        description.setText(post.description);
        categoryTag.setText(post.category);
        expireTag.setText("Expires in " + post.startDate);
        priorityTag.setText(post.urgency + " Priority");
        postedByValue.setText(post.employerName);
        locationValue.setText(post.address);
        rateValue.setText(
                post.rate.equalsIgnoreCase("Hourly") ?
                        "$" + post.pay + "/hr" : post.pay + " (fixed)"
        );
        startDateValue.setText(post.startDate);
        durationValue.setText(post.duration + " " + post.durationUnit);

        if (post.completed) {
            ratingFragment.setVisibility(View.VISIBLE);
            if ((post.ratedByEmployer && isEmployer) || (post.ratedByEmployee && !isEmployer)) setRatingSubmitted();
        } else {
            acceptButton.setVisibility(validator.showAcceptButton(post, isEmployer) ? View.VISIBLE : View.GONE);
            deleteButton.setVisibility(validator.showDeleteButton(post, isEmployer) ? View.VISIBLE : View.GONE);
            completeButton.setVisibility(validator.showCompleteButton(post, isEmployer) ? View.VISIBLE : View.GONE);
        }
    }

    private void setRatingSubmitted() {
        positiveButton.setVisibility(View.GONE);
        negativeButton.setVisibility(View.GONE);
        ratingHeading.setText(R.string.rating_thanks);
    }

    public void onClickAccept() {
        FirebaseCallback<PostModel> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<PostModel> resp) {
                moveToDashboardActivity(viewContext);
            }

            @Override
            public void onError(Response<PostModel> resp) {}
        };

        post.updateAcceptedTag(firebaseResponse, authManager);
    }

    public void onClickDelete() {
        FirebaseCallback<PostModel> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<PostModel> resp) {
                moveToDashboardActivity(viewContext);
            }

            @Override
            public void onError(Response<PostModel> resp) {}
        };

        post.updateDeletedTag(firebaseResponse);
    }

    public void onClickComplete() {
        processPayment();

//        FirebaseCallback<PostModel> firebaseResponse = new FirebaseCallback<>() {
//            @Override
//            public void onSuccess(Response<PostModel> resp) {
//                moveToDashboardActivity(viewContext);
//            }
//
//            @Override
//            public void onError(Response<PostModel> resp) {}
//        };
//
//        post.updateCompletedTag(firebaseResponse);
    }

    public void onClickPositiveRating() {
        FirebaseCallback<UserModel> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<UserModel> response) {
                UserModel newOtherUser = response.data;
                newOtherUser.upRatings++;
                setRatingSubmitted();

                FirebaseCallback<UserModel> updateRatingResponse = new FirebaseCallback<>() {
                    @Override
                    public void onSuccess(Response<UserModel> response) {}

                    @Override
                    public void onError(Response<UserModel> response) {}
                };

                List<String> newList = new ArrayList<>();
                if (isEmployer) newList.add(post.employeeId);
                else newList.add(post.employerId);

                newOtherUser.updateRating(updateRatingResponse, newList, FieldConstants.UserModelAttributes.UP_RATINGS);
                post.updateRatedByTag(updateRatingResponse, authManager.getUserModel().role);
            }

            @Override
            public void onError(Response<UserModel> response) {}
        };

        if (isEmployer) otherUserId = post.employeeId;
        else otherUserId = post.employerId;

        UserModel otherUser = new UserModel();
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(otherUserId);
        otherUser.readDocument(firebaseResponse, nestedDoc, UserModel.class);
    }

    public void onClickNegativeRating() {
        FirebaseCallback<UserModel> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<UserModel> response) {
                UserModel newOtherUser = response.data;
                newOtherUser.upRatings++;
                setRatingSubmitted();

                FirebaseCallback<UserModel> updateRatingResponse = new FirebaseCallback<>() {
                    @Override
                    public void onSuccess(Response<UserModel> response) {}

                    @Override
                    public void onError(Response<UserModel> response) {}
                };

                List<String> newList = new ArrayList<>();
                if (isEmployer) newList.add(post.employeeId);
                else newList.add(post.employerId);

                newOtherUser.updateRating(updateRatingResponse, newList, FieldConstants.UserModelAttributes.DOWN_RATINGS);
                post.updateRatedByTag(updateRatingResponse, authManager.getUserModel().role);
            }

            @Override
            public void onError(Response<UserModel> response) {}
        };

        if (isEmployer) otherUserId = post.employeeId;
        else otherUserId = post.employerId;

        UserModel otherUser = new UserModel();
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(otherUserId);
        otherUser.readDocument(firebaseResponse, nestedDoc, UserModel.class);
    }

    protected void processPayment() {
        Intent svc = new Intent(this, PayPalService.class);
        svc.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, payPalConfiguration);
        startService(svc);

        final String amount = post.pay; //switch this to value listed in db
        final PayPalPayment payment = new PayPalPayment(new BigDecimal(
                amount), "CAD", "QuickCash Transaction Complete", PayPalPayment.PAYMENT_INTENT_SALE);

        final Intent intent = new Intent(this, PaymentActivity.class);
        intent.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, payPalConfiguration);
        intent.putExtra(PaymentActivity.EXTRA_PAYMENT, payment);
        paypalActivityResultLauncher.launch(intent);
    }
}
