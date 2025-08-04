package com.example.quickcash.activities;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.example.quickcash.BuildConfig;
import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.NotificationsController;
import com.example.quickcash.models.NotificationModel;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.lib.Logger;
import com.example.quickcash.utils.validation.PostingDetailsValidation;
import com.paypal.android.sdk.payments.PayPalConfiguration;
import com.paypal.android.sdk.payments.PayPalPayment;
import com.paypal.android.sdk.payments.PayPalService;
import com.paypal.android.sdk.payments.PaymentActivity;
import com.paypal.android.sdk.payments.PaymentConfirmation;

import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PostDetails extends RunApp {
    private Context viewContext;
    private NotificationsController notificationsController;
    private PostModel post;
    private UserModel otherUser;
    private PostingDetailsValidation validator;
    private boolean isEmployer;
    private String otherUserId;

    protected ActivityResultLauncher<Intent> payPalActivityResultLauncher;
    protected PayPalConfiguration payPalConfiguration;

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
    private Button viewProfile;
    private ImageButton notificationButton;
    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;
    private LinearLayout ratingFragment;
    private TextView ratingHeading;
    private ImageButton positiveButton;
    private ImageButton negativeButton;
    private TextView paymentInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.posting_details);
        setViewCompat(this);

        this.viewContext = PostDetails.this;
        this.notificationsController = new NotificationsController();
        this.validator = new PostingDetailsValidation();
        this.initializeUI();
        this.configurePayPal();
        this.initPayPalActivity();

        boolean isDebug = getIntent().getBooleanExtra(EnvironmentConstants.DEBUG_TAG, true) && EnvironmentSettings.DEBUG;

        if (!isDebug) {
            Logger.debug(EnvironmentConstants.ESPRESSO_TAG, "Debugger is off");
            this.dependencyInjection();
            this.setupListeners();
            this.loadNotifications();
        }
    }

    private void dependencyInjection () {
        // Used when regularly running app.
        if (getIntent() != null && getIntent().hasExtra("post")) {
            this.post = getSelectedPost();
            if (post.accepted) viewProfile.setVisibility(View.VISIBLE);
            this.isEmployer = this.authManager.getUserModel().role.equals(FieldConstants.ROLE_TYPES.EMPLOYER);
            this.otherUser = this.authManager.getUserModel();
            this.displayPostDetails();
        }
    }

    public void dependencyInjection (PostModel post, UserModel otherUser, boolean isEmployer) {
        // Used when testing with mocks.
        this.post = post;
        this.isEmployer = isEmployer;
        this.otherUser = otherUser;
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
        notificationButton = findViewById(R.id.notificationButton);
        acceptButton = findViewById(R.id.acceptButton);
        deleteButton = findViewById(R.id.deleteButton);
        completeButton = findViewById(R.id.completedButton);
        ratingFragment = findViewById(R.id.ratingFragment);
        ratingHeading = findViewById(R.id.ratingHeading);
        paymentInfo = findViewById(R.id.paymentInfo);
        positiveButton = findViewById(R.id.positiveButton);
        negativeButton = findViewById(R.id.negativeButton);
        homeButton = findViewById(R.id.homeButton);
        profileButton = findViewById(R.id.profileButton);
        postingsButton = findViewById(R.id.postingsButton);
        viewProfile = findViewById(R.id.viewProfileButton);
    }

    private void setupListeners() {
        viewProfile.setText(isEmployer ? R.string.view_employee_profile : R.string.view_employer_profile);

        if (post.completed) {
            positiveButton.setOnClickListener(v -> onClickPositiveRating());
            negativeButton.setOnClickListener(v -> onClickNegativeRating());
        } else {
            acceptButton.setOnClickListener(v -> onClickAccept());
            deleteButton.setOnClickListener(v -> onClickDelete());
            completeButton.setOnClickListener(v -> onClickComplete());
        }
        notificationButton.setOnClickListener(v -> moveToNotificationsActivity(viewContext));
        homeButton.setOnClickListener(v -> moveToDashboardActivity(viewContext));
        profileButton.setOnClickListener(v -> moveToAccountSettingsActivity(viewContext));

        postingsButton.setOnClickListener(v -> {
            if (isEmployer) moveToJobPostActivity(viewContext);
            else moveToJobSearchActivity(viewContext);
        });

        viewProfile.setOnClickListener(v -> {
            if (isEmployer) moveToPublicProfileActivity(viewContext, post.employeeId);
            else moveToPublicProfileActivity(viewContext, post.employerId);
        });
    }

    private PostModel getSelectedPost() {
        return this.getIntent().getSerializableExtra("post", PostModel.class);
    }

    public void displayPostDetails() {
        postingsButton.setImageResource(isEmployer ? R.drawable.create_post_button : R.drawable.postings_button);
        jobTitle.setText(post.title);
        description.setText(post.description);
        categoryTag.setText(post.category);
        expireTag.setText(String.format("Expires in %s", post.startDate));
        priorityTag.setText(String.format("%s Priority", post.urgency));
        postedByValue.setText(post.employerName);
        locationValue.setText(post.address);
        paymentInfo.setText(post.transactionID);
        rateValue.setText(String.format("$%s (fixed)", post.pay));
        startDateValue.setText(post.startDate);
        durationValue.setText(String.format("%s %s", post.duration, post.durationUnit));

        if (post.completed) {
            ratingFragment.setVisibility(View.VISIBLE);
            if ((post.ratedByEmployer && isEmployer) || (post.ratedByEmployee && !isEmployer)) setRatingSubmitted();
        } else {
            acceptButton.setVisibility(validator.showAcceptButton(post, isEmployer) ? View.VISIBLE : View.GONE);
            deleteButton.setVisibility(validator.showDeleteButton(post, isEmployer) ? View.VISIBLE : View.GONE);
            completeButton.setVisibility(validator.showCompleteButton(post, isEmployer) ? View.VISIBLE : View.GONE);
        }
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

    private void setRatingSubmitted() {
        positiveButton.setVisibility(View.GONE);
        negativeButton.setVisibility(View.GONE);
        ratingHeading.setText(R.string.rating_thanks);
    }

    public void onClickAccept() {
        FirebaseCallback<PostModel> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<PostModel> response) {
                moveToDashboardActivity(viewContext);
            }

            @Override
            public void onError(Response<PostModel> response) {}
        };

        post.updateAcceptedTag(firebaseResponse, authManager);
    }

    public void onClickDelete() {
        FirebaseCallback<PostModel> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<PostModel> response) {
                moveToDashboardActivity(viewContext);
            }

            @Override
            public void onError(Response<PostModel> response) {}
        };

        post.updateDeletedTag(firebaseResponse);
    }

    public void onClickComplete() {
        processPayment();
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
                post.updateRatedByTag(updateRatingResponse, otherUser.role);
            }

            @Override
            public void onError(Response<UserModel> response) {}
        };

        if (isEmployer) otherUserId = post.employeeId;
        else otherUserId = post.employerId;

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
                post.updateRatedByTag(updateRatingResponse, otherUser.role);
            }

            @Override
            public void onError(Response<UserModel> response) {}
        };

        if (isEmployer) otherUserId = post.employeeId;
        else otherUserId = post.employerId;

        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(otherUserId);
        otherUser.readDocument(firebaseResponse, nestedDoc, UserModel.class);
    }

    protected void configurePayPal() {
        payPalConfiguration = new PayPalConfiguration()
                .environment(PayPalConfiguration.ENVIRONMENT_SANDBOX)
                .clientId(BuildConfig.PAYPAL_CLIENT_ID);
    }

    protected void initPayPalActivity() {
        payPalActivityResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        final PaymentConfirmation confirmation = result.getData().getParcelableExtra(PaymentActivity.EXTRA_RESULT_CONFIRMATION);

                        if (confirmation != null) {
                            try {
                                String paymentDetails = confirmation.toJSONObject().toString(4);
                                JSONObject payObj = new JSONObject(paymentDetails);
                                String payId = payObj.getJSONObject(FieldConstants.PayPalAttributes.RESPONSE).getString(FieldConstants.PayPalAttributes.ID);

                                FirebaseCallback<PostModel> firebaseResponse = new FirebaseCallback<>() {
                                    @Override
                                    public void onSuccess(Response<PostModel> response) {
                                        addToTotalIncome();
                                        moveToDashboardActivity(viewContext);
                                    }

                                    @Override
                                    public void onError(Response<PostModel> response) {}
                                };

                                post.updateCompletedTag(firebaseResponse, payId);
                            } catch (JSONException e) {
                                Logger.error(EnvironmentConstants.PAYPAL_TAG, "Error completing transaction");
                            }
                        }
                    } else if (result.getResultCode() == PaymentActivity.RESULT_EXTRAS_INVALID) {
                        Logger.debug(EnvironmentConstants.PAYPAL_TAG, "Launcher Invalid");
                    } else if (result.getResultCode() == Activity.RESULT_CANCELED) {
                        Logger.debug(EnvironmentConstants.PAYPAL_TAG, "Launcher Cancelled");
                    }
                });
    }

    protected void processPayment() {
        final String amount = post.pay;
        final PayPalPayment payment = new PayPalPayment(new BigDecimal(
                amount), EnvironmentConstants.CURRENCY, EnvironmentConstants.TRANSACTION_SUCCESS, PayPalPayment.PAYMENT_INTENT_SALE);

        final Intent intent = new Intent(this, PaymentActivity.class);
        intent.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, payPalConfiguration);
        intent.putExtra(PaymentActivity.EXTRA_PAYMENT, payment);
        payPalActivityResultLauncher.launch(intent);
    }

    protected void addToTotalIncome() {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(post.employeeId);

        FirebaseCallback<UserModel> firebaseResponse = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<UserModel> response) {
                UserModel newUser = response.data;
                double pay = Float.parseFloat(post.pay.replace("$", ""));
                double newTotalIncome = newUser.totalIncome + pay;

                FirebaseCallback<Void> firebaseUserResponse = new FirebaseCallback<>() {
                    @Override
                    public void onSuccess(Response<Void> response) {}

                    @Override
                    public void onError(Response<Void> response) {}
                };

                Map<String, Object> fieldsToUpdate = new HashMap<>();
                fieldsToUpdate.put(FieldConstants.UserModelAttributes.TOTAL_INCOME, newTotalIncome);
                newUser.updateUserInformation(firebaseUserResponse, nestedDoc, fieldsToUpdate);
            }

            @Override
            public void onError(Response<UserModel> response) {}
        };

        otherUser.readDocument(firebaseResponse, nestedDoc, UserModel.class);
    }
}
