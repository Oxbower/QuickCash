package com.example.quickcash.controllers;

import androidx.annotation.NonNull;

import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.InputConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

public class PostController {
    private final AuthManager authManager;
    private final UserModel currentUser = new UserModel();
    public ArrayList<PostModel> allPosts;
    public ArrayList<PostModel> openPosts;
    public ArrayList<PostModel> deletedPosts;

    public PostController(AuthManager authManager) {
        this.authManager = authManager;
        currentUser.setAuthManager(this.authManager);
        allPosts = new ArrayList<>();
        openPosts = new ArrayList<>();
        deletedPosts = new ArrayList<>();
    }

    private static int getPostDurationHours(int duration, @NonNull String durationUnit) {
        int durationHours = duration;
        int hoursInDay = 24;
        int daysInWeek = 7;
        int daysInMonth = 30;

        switch (durationUnit) {
            case "Hours":
                break;
            case "Days":
                durationHours *= hoursInDay;
                break;
            case "Weeks":
                durationHours *= (hoursInDay * daysInWeek);
                break;
            case "Months":
                durationHours *= (hoursInDay * daysInMonth);
                break;
        }

        return durationHours;
    }

    private static int getPostDurationHours(String duration, @NonNull String durationUnit) {
        int durationHours = Integer.parseInt(duration);
        int hoursInDay = 24;
        int daysInWeek = 7;
        int daysInMonth = 30;

        switch (durationUnit) {
            case "Hours":
                break;
            case "Days":
                durationHours *= hoursInDay;
                break;
            case "Weeks":
                durationHours *= (hoursInDay * daysInWeek);
                break;
            case "Months":
                durationHours *= (hoursInDay * daysInMonth);
                break;
        }

        return durationHours;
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
                callback.onSuccess(new Response<>(true, null, ResponseTypes.SUCCESS));
            }

            @Override
            public void onError(Response<List<PostModel>> response) {}
        };

        PostModel postModel = new PostModel();
        List<String> nestedDoc = new ArrayList<>();
        postModel.readListDocument(postCallback, nestedDoc, PostModel.class);
    }

    public void initializePostingLists() {
        // Location range filter logic to be implemented in iteration 3.
        initializeOpenPostings();
        initializeDeletedPostings();
    }

    private void initializeOpenPostings() {
        fillPostingsList(openPosts, false);
    }

    private void initializeDeletedPostings() {
        fillPostingsList(deletedPosts, true);
    }

    private void fillPostingsList(ArrayList<PostModel> postingsList, boolean deleted) {
        for (PostModel posting : allPosts) {
            if (posting.deleted == deleted) {
                postingsList.add(posting);
            }
        }
    }

    public ArrayList<PostModel> search(@NonNull String searchParams) {
        String[] params = searchParams.toLowerCase().split(" ");
        ArrayList<PostModel> searchResults = new ArrayList<>();

        if (searchParams.isEmpty()) {
            searchResults.addAll(openPosts);
        } else {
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

    public ArrayList<PostModel> filter(@NonNull HashMap<String, Object> filters) {
        ArrayList<PostModel> filteredPosts = new ArrayList<>(openPosts);
        filteredPosts = filterByCategory(filters, filteredPosts);
        filteredPosts = filterByPayRange(filters, filteredPosts);
        filteredPosts = filterByDurationRange(filters, filteredPosts);
        filteredPosts = filterByUrgency(filters, filteredPosts);
        return filteredPosts;
    }

    public ArrayList<PostModel> filterByEmployers(ArrayList<String> employerIDs, @NonNull ArrayList<PostModel> posts) {
        ArrayList<PostModel> searchResults = new ArrayList<>();
        for (PostModel posting : posts) {
            if (employerIDs.contains(posting.id.employerId)) {
                searchResults.add(posting);
            }
        }
        return searchResults;
    }

    public ArrayList<PostModel> filterByCategory(ArrayList<String> categories, @NonNull ArrayList<PostModel> posts) {
        ArrayList<PostModel> searchResults = new ArrayList<>();
        for (PostModel posting : posts) {
            if (categories.contains(posting.category)) {
                searchResults.add(posting);
            }
        }
        return searchResults;
    }

    private ArrayList<PostModel> filterByCategory(@NonNull HashMap<String, Object> filters, ArrayList<PostModel> filteredPosts) {
        String jobType = Objects.requireNonNull(filters.get(InputConstants.HASH_MAP_KEY.get(0))).toString();
        if (!jobType.isEmpty()) {
            ArrayList<String> cat = new ArrayList<>();
            cat.add(jobType);
            filteredPosts = filterByCategory(cat, filteredPosts);
        }
        return filteredPosts;
    }

    public ArrayList<PostModel> filterByPayRange(int minPay, int maxPay, @NonNull ArrayList<PostModel> posts) {
        ArrayList<PostModel> searchResults = new ArrayList<>();
        for (PostModel posting : posts) {
            int pay = Integer.parseInt(posting.pay);
            if (minPay <= pay && pay <= maxPay) {
                searchResults.add(posting);
            }
        }
        return searchResults;
    }

    private ArrayList<PostModel> filterByPayRange(@NonNull HashMap<String, Object> filters, ArrayList<PostModel> filteredPosts) {
        int minPay = (int) Objects.requireNonNull(filters.get(InputConstants.HASH_MAP_KEY.get(1)));
        int maxPay = (int) Objects.requireNonNull(filters.get(InputConstants.HASH_MAP_KEY.get(2)));
        boolean minPaySet = minPay >= 0;
        boolean maxPaySet = maxPay >= 0;
        if (minPaySet && maxPaySet) {
            filteredPosts = filterByPayRange(minPay, maxPay, filteredPosts);
        } else if (maxPaySet) {
            filteredPosts = filterByMaxPay(maxPay, filteredPosts);
        } else if (minPaySet) {
            filteredPosts = filterByMinPay(minPay, filteredPosts);
        }
        return filteredPosts;
    }

    public ArrayList<PostModel> filterByMinPay(int minPay, @NonNull ArrayList<PostModel> posts) {
        ArrayList<PostModel> searchResults = new ArrayList<>();
        for (PostModel posting : posts) {
            int pay = Integer.parseInt(posting.pay);
            if (minPay <= pay) {
                searchResults.add(posting);
            }
        }
        return searchResults;
    }

    public ArrayList<PostModel> filterByMaxPay(int maxPay, @NonNull ArrayList<PostModel> posts) {
        ArrayList<PostModel> searchResults = new ArrayList<>();
        for (PostModel posting : posts) {
            int pay = Integer.parseInt(posting.pay);
            if (maxPay >= pay) {
                searchResults.add(posting);
            }
        }
        return searchResults;
    }

    public ArrayList<PostModel> filterByDurationRange(int minDuration, int maxDuration, String durationUnit, @NonNull ArrayList<PostModel> posts) {
        int minDurationHours = getPostDurationHours(minDuration, durationUnit);
        int maxDurationHours = getPostDurationHours(maxDuration, durationUnit);
        ArrayList<PostModel> searchResults = new ArrayList<>();
        for (PostModel posting : posts) {
            int postDurationHours = getPostDurationHours(posting.duration, posting.durationUnit);
            if (minDurationHours <= postDurationHours && maxDurationHours >= postDurationHours) {
                searchResults.add(posting);
            }
        }
        return searchResults;
    }

    private ArrayList<PostModel> filterByDurationRange(@NonNull HashMap<String, Object> filters, ArrayList<PostModel> filteredPosts) {
        int minDuration = (int) Objects.requireNonNull(filters.get(InputConstants.HASH_MAP_KEY.get(3)));
        int maxDuration = (int) Objects.requireNonNull(filters.get(InputConstants.HASH_MAP_KEY.get(4)));
        String durationUnit = (String) Objects.requireNonNull(filters.get(InputConstants.HASH_MAP_KEY.get(5)));
        boolean minDurSet = minDuration >= 0;
        boolean maxDurSet = maxDuration >= 0;
        if (minDurSet && maxDurSet) {
            filteredPosts = filterByDurationRange(minDuration, maxDuration, InputConstants.HASH_MAP_KEY.get(5), filteredPosts);
        } else if (maxDurSet) {
            filteredPosts = filterByMaxDuration(maxDuration, durationUnit, filteredPosts);
        } else if (minDurSet) {
            filteredPosts = filterByMinDuration(minDuration, durationUnit, filteredPosts);
        }
        return filteredPosts;
    }

    public ArrayList<PostModel> filterByMinDuration(int minDuration, String durationUnit, @NonNull ArrayList<PostModel> posts) {
        int minDurationHours = getPostDurationHours(minDuration, durationUnit);
        ArrayList<PostModel> searchResults = new ArrayList<>();
        for (PostModel posting : posts) {
            int postDurationHours = getPostDurationHours(posting.duration, posting.durationUnit);
            if (minDurationHours <= postDurationHours) {
                searchResults.add(posting);
            }
        }
        return searchResults;
    }

    public ArrayList<PostModel> filterByMaxDuration(int maxDuration, String durationUnit, @NonNull ArrayList<PostModel> posts) {
        int maxDurationHours = getPostDurationHours(maxDuration, durationUnit);
        ArrayList<PostModel> searchResults = new ArrayList<>();
        for (PostModel posting : posts) {
            int postDurationHours = getPostDurationHours(posting.duration, posting.durationUnit);
            if (maxDurationHours >= postDurationHours) {
                searchResults.add(posting);
            }
        }
        return searchResults;
    }

    public ArrayList<PostModel> filterByUrgency(@NonNull String urgency, ArrayList<PostModel> posts) {
        ArrayList<PostModel> searchResults = new ArrayList<>();
        if (urgency.isEmpty()) {
            searchResults.addAll(posts);
            return searchResults;
        }
        for (PostModel post : posts) {
            if (post.urgency.equals(urgency)) {
                searchResults.add(post);
            }
        }
        return searchResults;
    }

    public ArrayList<PostModel> filterByUrgency(@NonNull HashMap<String, Object> filters, ArrayList<PostModel> posts) {
        String urgency = (String) filters.get(InputConstants.HASH_MAP_KEY.get(6));
        if (urgency == null) {
            urgency = "";
        }
        return filterByUrgency(urgency, posts);
    }
}
