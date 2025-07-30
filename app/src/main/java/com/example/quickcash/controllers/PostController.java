package com.example.quickcash.controllers;

import androidx.annotation.NonNull;

import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.lib.DistanceCalculator;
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
    public static List<PostModel> localPosts;
    public static List<PostModel> openPosts;
    public static List<PostModel> deletedPosts;

    public PostController(AuthManager authManager) {
        this.authManager = authManager;
        currentUser.setAuthManager(this.authManager);
        this.objectFilter = new ObjectFilter<>();
        allPosts = new ArrayList<>();
        localPosts = new ArrayList<>();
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

    public <T> void getPostByPoster(FirebaseCallback<T> callback) {
        // To be implemented in iteration 3.
    }

    public <T> void compilePostingsList(FirebaseCallback<T> callback) {
        FirebaseCallback<List<PostModel>> postCallback = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<List<PostModel>> response) {
                List<PostModel> postList = response.data;
                allPosts.addAll(postList);

                //allow pre-filtering according to user setting, also purge db this will break everything
                double radius = Double.parseDouble("" + authManager.getUserModel().locationRadius);
                //these exists in us2, ill add them in here anyway :P
                double userLat = authManager.getUserModel().latitude;
                double userLon = authManager.getUserModel().longitude;

                HashMap<String, Object> filters = new HashMap<>();
                filters.put(FieldConstants.FILTER_KEYS.USER_LONGITUDE, userLon);
                filters.put(FieldConstants.FILTER_KEYS.USER_LATITUDE, userLat);
                filters.put(FieldConstants.FILTER_KEYS.RADIUS, radius);

                localPosts.addAll(filterByRadius(filters, allPosts));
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

        //openPost should filter localPosts
        openPosts = dynamicFiltering(filters, localPosts);

        filters.put(FieldConstants.PostModelAttributes.DELETED, true);
        deletedPosts = dynamicFiltering(filters, localPosts);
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

    public List<PostModel> filter(@NonNull Map<String, Object> filters) {
        //filter openPosts, however if radius is sent in as part of the filters will need to generate
        //a new list where openPosts should be a descendant of allPosts and not localPosts
        boolean filteringByRadius = filters.containsKey(FieldConstants.FILTER_KEYS.RADIUS);

        List<PostModel> filteredPosts;
        if (filteringByRadius) {
            Map<String, Object> innerfilters = new HashMap<>();
            innerfilters.put(FieldConstants.PostModelAttributes.DELETED, false);
            innerfilters.put(FieldConstants.PostModelAttributes.ACCEPTED, false);
            filteredPosts = new ArrayList<>(dynamicFiltering(innerfilters, allPosts));
        } else {
            filteredPosts = new ArrayList<>(openPosts);
        }

        filteredPosts = filterByCategory(filters, filteredPosts);
        filteredPosts = filterByPayRange(filters, filteredPosts);
        filteredPosts = filterByDurationRange(filters, filteredPosts);
        filteredPosts = filterByUrgency(filters, filteredPosts);

        if (filteringByRadius) filteredPosts = filterByRadius(filters, filteredPosts);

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

    private List<PostModel> filterByCategory(@NonNull Map<String, Object> filters, List<PostModel> filteredPosts) {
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

    private List<PostModel> filterByPayRange(@NonNull Map<String, Object> filters, List<PostModel> filteredPosts) {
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

    private List<PostModel> filterByDurationRange(@NonNull Map<String, Object> filters, List<PostModel> filteredPosts) {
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

    private List<PostModel> filterByUrgency(@NonNull Map<String, Object> filters, List<PostModel> posts) {
        String urgency = (String) filters.get(FieldConstants.FILTER_KEYS.URGENCY);
        if (urgency == null) urgency = "";

        return filterByUrgency(urgency, posts);
    }

    private List<PostModel> filterByRadius(@NonNull Map<String, Object> filters, List<PostModel> posts) {
        double radius = (double) Objects.requireNonNull(filters.get(FieldConstants.FILTER_KEYS.RADIUS));
        double lat = (double) Objects.requireNonNull(filters.get(FieldConstants.FILTER_KEYS.USER_LATITUDE));
        double lon = (double) Objects.requireNonNull(filters.get(FieldConstants.FILTER_KEYS.USER_LONGITUDE));

        return filterByRadius(lat, lon, radius, posts);
    }

   public List<PostModel> filterByRadius(double userLat, double userLon, double radius, @NonNull List<PostModel> posts) {
       List<PostModel> searchResult = new ArrayList<>();

       for (PostModel post : posts) {
           double postLat = post.latitude;
           double postLon = post.longitude;
           double distanceKm = DistanceCalculator.calculateDistance(userLat, userLon, postLat, postLon);
           if (distanceKm <= radius) searchResult.add(post);
       }

       return searchResult;
   }
}
