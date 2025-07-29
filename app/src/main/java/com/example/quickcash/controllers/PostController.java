package com.example.quickcash.controllers;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.lib.ObjectFilter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class PostController {
    private final AuthManager authManager;
    private final UserModel currentUser = new UserModel();
    private final ObjectFilter<PostModel> objectFilter;
    public static List<PostModel> allPosts;
    public static List<PostModel> openPosts;
    public static List<PostModel> deletedPosts;

    public PostController(AuthManager authManager) {
        this.authManager = authManager;
        currentUser.setAuthManager(this.authManager);
        this.objectFilter = new ObjectFilter<>();
        allPosts = new ArrayList<>();
        openPosts = new ArrayList<>();
        deletedPosts = new ArrayList<>();
    }

    private static int getPostDurationHours(int duration, @NonNull String durationUnit) {
        int durationHours = duration;
        int hoursInDay = FieldConstants.TIME_UNITS.HOURS_IN_DAY;
        int daysInWeek = FieldConstants.TIME_UNITS.DAYS_IN_WEEK;
        int daysInMonth = FieldConstants.TIME_UNITS.DAYS_IN_MONTH;

        switch (durationUnit) {
            case FieldConstants.DURATION_UNITS.DAYS:
                durationHours *= hoursInDay;
                break;
            case FieldConstants.DURATION_UNITS.WEEKS:
                durationHours *= (hoursInDay * daysInWeek);
                break;
            case FieldConstants.DURATION_UNITS.MONTHS:
                durationHours *= (hoursInDay * daysInMonth);
                break;
            default:
                break;
        }

        return durationHours;
    }

    private static int getPostDurationHours(String duration, @NonNull String durationUnit) {
        return getPostDurationHours(Integer.parseInt(duration), durationUnit);
    }

    public <T> void createNewPost(FirebaseCallback<T> callback, PostModel post) {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(currentUser.getUID());

        FirebaseCallback<UserModel> userCallback = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<UserModel> response) {
                UserModel user = response.data;
                FirebaseCallback<PostModel> postCallback = new FirebaseCallback<>() {
                    @Override
                    public void onSuccess(Response<PostModel> response) {
                        callback.onSuccess(new Response<>(true, null, ResponseTypes.SUCCESS));
                    }

                    @Override
                    public void onError(Response<PostModel> response) {
                        callback.onError(new Response<>(false, null, ResponseTypes.SERVER_ERROR));
                    }
                };

                post.setAuthManager(authManager);
                post.genID(user.name);
                post.writeDocument(postCallback);
            }

            @Override
            public void onError(Response<UserModel> response) {}
        };

        currentUser.readDocument(userCallback, nestedDoc, UserModel.class);
    }

    public <T> void getPostByCategory(FirebaseCallback<T> callback) {
        // To be implemented in iteration 3.
        List<String> nestedDoc = new ArrayList<>();
    }

    public void getPostByPoster(String employerId, FirebaseCallback<List<PostModel>> callback) {
        PostModel postModel = new PostModel();
        List<String> nestedDoc = new ArrayList<>();

        postModel.readListDocument(new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<List<PostModel>> response) {
                List<PostModel> employerPosts = new ArrayList<>();
                for (PostModel post : response.data) {
                    if (employerId.equals(post.employerId)) {
                        employerPosts.add(post);
                    }
                }
                callback.onSuccess(new Response<>(true, employerPosts, ResponseTypes.SUCCESS));
            }

            @Override
            public void onError(Response<List<PostModel>> response) {
                callback.onError(new Response<>(false, null, ResponseTypes.SERVER_ERROR));
            }
        }, nestedDoc, PostModel.class);
    }

    public void getCompletedJobsByEmployee(String employeeId, FirebaseCallback<List<PostModel>> callback) {
        PostModel postModel = new PostModel();
        List<String> nestedDoc = new ArrayList<>();

        postModel.readListDocument(new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<List<PostModel>> response) {
                List<PostModel> completedJobs = new ArrayList<>();
                for (PostModel post : response.data) {
                    if (post != null && post.completed && employeeId.equals(post.employeeId)) {
                        completedJobs.add(post);
                    }
                }

                callback.onSuccess(new Response<>(true, completedJobs, ResponseTypes.SUCCESS));
            }

            @Override
            public void onError(Response<List<PostModel>> response) {
                callback.onError(new Response<>(false, null, ResponseTypes.SERVER_ERROR));
            }
        }, nestedDoc, PostModel.class);
    }

    public void checkIfUsersWorkedTogether(String employerId, String employeeId, FirebaseCallback<Boolean> callback) {
        PostModel postModel = new PostModel();
        List<String> nestedDoc = new ArrayList<>();

        postModel.readListDocument(new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<List<PostModel>> response) {
                for (PostModel post : response.data) {
                    if (post.completed) {
                        String postEmployeeId = post.employeeId;
                        String postEmployerId = post.employerId;

                        if(employerId.equals(postEmployerId) && employeeId.equals(postEmployeeId)) {
                            callback.onSuccess(new Response<>(true, true, ResponseTypes.SUCCESS));
                            return;
                        }
                    }
                }
                callback.onSuccess(new Response<>(true, false, ResponseTypes.SUCCESS));
            }

            @Override
            public void onError(Response<List<PostModel>> response) {
                callback.onError(new Response<>(false, null, ResponseTypes.SERVER_ERROR));
            }
        }, nestedDoc, PostModel.class);
    }

    public <T> void compilePostingsList(FirebaseCallback<T> callback) {
        FirebaseCallback<List<PostModel>> postCallback = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<List<PostModel>> response) {
                List<PostModel> postList = response.data;
                allPosts.addAll(postList);
                callback.onSuccess(new Response<>(true, null, ResponseTypes.SUCCESS));
            }

            @Override
            public void onError(Response<List<PostModel>> response) {}
        };

        PostModel postModel = new PostModel();
        List<String> nestedDoc = new ArrayList<>();
        postModel.readListDocument(postCallback, nestedDoc, PostModel.class);
    }

    public List<PostModel> dynamicFiltering(Map<String, Object> filters, List<PostModel> posts) {
        return objectFilter.dynamicFilter(filters, posts);
    }

    public void initializePostingLists() {
        // Location range filter logic to be implemented in iteration 3.
        Map<String, Object> filters = new HashMap<>();
        filters.put(FieldConstants.PostModelAttributes.DELETED, false);
        filters.put(FieldConstants.PostModelAttributes.ACCEPTED, false);
        openPosts = dynamicFiltering(filters, allPosts);

        filters.put(FieldConstants.PostModelAttributes.DELETED, true);
        deletedPosts = dynamicFiltering(filters, allPosts);
    }

    public List<PostModel> search(@NonNull String searchParams) {
        String[] params = searchParams.toLowerCase().split(" ");
        List<PostModel> searchResults = new ArrayList<>();

        if (searchParams.isEmpty()) searchResults.addAll(openPosts);
        else {
            for (PostModel posting : openPosts) {
                if (posting.title.equals(searchParams)) searchResults.add(posting);
            }

            if (!searchResults.isEmpty()) return searchResults;

            for (PostModel posting : openPosts) {
                String postingTitle = posting.title.toLowerCase();
                List<String> postingKeywords = Arrays.asList(postingTitle.split(" "));

                for (String keyword : params) {
                    if (postingKeywords.contains(keyword)) {
                        searchResults.add(posting);
                        break;
                    }
                }
            }
        }

        return searchResults;
    }

    public List<PostModel> filter(@NonNull HashMap<String, Object> filters) {
        List<PostModel> filteredPosts = new ArrayList<>(openPosts);
        filteredPosts = filterByCategory(filters, filteredPosts);
        filteredPosts = filterByPayRange(filters, filteredPosts);
        filteredPosts = filterByDurationRange(filters, filteredPosts);
        filteredPosts = filterByUrgency(filters, filteredPosts);
        return filteredPosts;
    }

    public List<PostModel> filterByEmployers(List<String> employerIDs, @NonNull List<PostModel> posts) {
        List<PostModel> searchResults = new ArrayList<>();
        for (PostModel posting : posts) {
            if (employerIDs.contains(posting.id.employerId)) {
                searchResults.add(posting);
            }
        }
        return searchResults;
    }

    public List<PostModel> filterByCategory(List<String> categories, @NonNull List<PostModel> posts) {
        return objectFilter.multiSelectFilter(FieldConstants.PostModelAttributes.CATEGORY, new ArrayList<>(categories), posts);
    }

    private List<PostModel> filterByCategory(@NonNull HashMap<String, Object> filters, List<PostModel> filteredPosts) {
        String jobCategory = Objects.requireNonNull(filters.get(FieldConstants.FILTER_KEYS.JOB_CATEGORY)).toString();

        if (!jobCategory.isEmpty()) {
            List<String> cat = new ArrayList<>();
            cat.add(jobCategory);
            filteredPosts = filterByCategory(cat, filteredPosts);
        }

        return filteredPosts;
    }

    public List<PostModel> filterByPayRange(int minPay, int maxPay, @NonNull List<PostModel> posts) {
        List<PostModel> searchResults = new ArrayList<>();

        for (PostModel posting : posts) {
            int pay = Integer.parseInt(posting.pay);
            if (minPay <= pay && pay <= maxPay) searchResults.add(posting);
        }

        return searchResults;
    }

    private List<PostModel> filterByPayRange(@NonNull HashMap<String, Object> filters, List<PostModel> filteredPosts) {
        int minPay = (int) Objects.requireNonNull(filters.get(FieldConstants.FILTER_KEYS.MIN_PAY));
        int maxPay = (int) Objects.requireNonNull(filters.get(FieldConstants.FILTER_KEYS.MAX_PAY));
        boolean minPaySet = minPay >= 0;
        boolean maxPaySet = maxPay >= 0;

        if (minPaySet && maxPaySet) filteredPosts = filterByPayRange(minPay, maxPay, filteredPosts);
        else if (maxPaySet) filteredPosts = filterByMaxPay(maxPay, filteredPosts);
        else if (minPaySet) filteredPosts = filterByMinPay(minPay, filteredPosts);

        return filteredPosts;
    }

    private List<PostModel> filterByMinPay(int minPay, @NonNull List<PostModel> posts) {
        List<PostModel> searchResults = new ArrayList<>();

        for (PostModel posting : posts) {
            int pay = Integer.parseInt(posting.pay);
            if (minPay <= pay) searchResults.add(posting);
        }

        return searchResults;
    }

    private List<PostModel> filterByMaxPay(int maxPay, @NonNull List<PostModel> posts) {
        List<PostModel> searchResults = new ArrayList<>();

        for (PostModel posting : posts) {
            int pay = Integer.parseInt(posting.pay);
            if (maxPay >= pay) searchResults.add(posting);
        }

        return searchResults;
    }

    public List<PostModel> filterByDurationRange(int minDuration, int maxDuration, String durationUnit, @NonNull List<PostModel> posts) {
        int minDurationHours = getPostDurationHours(minDuration, durationUnit);
        int maxDurationHours = getPostDurationHours(maxDuration, durationUnit);
        List<PostModel> searchResults = new ArrayList<>();

        for (PostModel posting : posts) {
            int postDurationHours = getPostDurationHours(posting.duration, posting.durationUnit);
            if (minDurationHours <= postDurationHours && maxDurationHours >= postDurationHours) searchResults.add(posting);
        }

        return searchResults;
    }

    private List<PostModel> filterByDurationRange(@NonNull HashMap<String, Object> filters, List<PostModel> filteredPosts) {
        int minDuration = (int) Objects.requireNonNull(filters.get(FieldConstants.FILTER_KEYS.MIN_DURATION));
        int maxDuration = (int) Objects.requireNonNull(filters.get(FieldConstants.FILTER_KEYS.MAX_DURATION));
        String durationUnit = (String) Objects.requireNonNull(filters.get(FieldConstants.FILTER_KEYS.DURATION_UNITS));
        boolean minDurSet = minDuration >= 0;
        boolean maxDurSet = maxDuration >= 0;

        if (minDurSet && maxDurSet) filteredPosts = filterByDurationRange(minDuration, maxDuration, FieldConstants.FILTER_KEYS.DURATION_UNITS, filteredPosts);
        else if (maxDurSet) filteredPosts = filterByMaxDuration(maxDuration, durationUnit, filteredPosts);
        else if (minDurSet) filteredPosts = filterByMinDuration(minDuration, durationUnit, filteredPosts);

        return filteredPosts;
    }

    private List<PostModel> filterByMinDuration(int minDuration, String durationUnit, @NonNull List<PostModel> posts) {
        int minDurationHours = getPostDurationHours(minDuration, durationUnit);
        List<PostModel> searchResults = new ArrayList<>();

        for (PostModel posting : posts) {
            int postDurationHours = getPostDurationHours(posting.duration, posting.durationUnit);
            if (minDurationHours <= postDurationHours) searchResults.add(posting);
        }

        return searchResults;
    }

    private List<PostModel> filterByMaxDuration(int maxDuration, String durationUnit, @NonNull List<PostModel> posts) {
        int maxDurationHours = getPostDurationHours(maxDuration, durationUnit);
        List<PostModel> searchResults = new ArrayList<>();

        for (PostModel posting : posts) {
            int postDurationHours = getPostDurationHours(posting.duration, posting.durationUnit);
            if (maxDurationHours >= postDurationHours) searchResults.add(posting);
        }

        return searchResults;
    }

    public List<PostModel> filterByUrgency(@NonNull String urgency, List<PostModel> posts) {
        List<PostModel> searchResults = new ArrayList<>();

        if (urgency.isEmpty()) {
            searchResults.addAll(posts);
            return searchResults;
        }

        for (PostModel post : posts) {
            if (post.urgency.equals(urgency)) searchResults.add(post);
        }

        return searchResults;
    }

    private List<PostModel> filterByUrgency(@NonNull HashMap<String, Object> filters, List<PostModel> posts) {
        String urgency = (String) filters.get(FieldConstants.FILTER_KEYS.URGENCY);
        if (urgency == null) urgency = "";

        return filterByUrgency(urgency, posts);
    }
}
