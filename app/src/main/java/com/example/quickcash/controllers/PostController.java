package com.example.quickcash.controllers;

import androidx.annotation.NonNull;

import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.InputConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.lib.Logger;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PostController {
    private AuthManager authManager;
    public ArrayList<PostModel> allPosts;
    public ArrayList<PostModel> openPosts;
    public ArrayList<PostModel> deletedPosts;
    private UserModel currentUser = new UserModel();

    public PostController(AuthManager authManager) {
        this.authManager = authManager;
        currentUser.setAuthManager(this.authManager);
        allPosts = new ArrayList<>();
        openPosts = new ArrayList<>();
        deletedPosts = new ArrayList<>();
    }

    public <T> void createNewPost(FirebaseCallback<T> callback, PostModel post) {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(currentUser.getUID());
        FirebaseCallback<UserModel> userCallback = new FirebaseCallback<UserModel>() {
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
            public void onError(Response<UserModel> response) {
            }
        };
        currentUser.readDocument(userCallback, nestedDoc, UserModel.class);

    }

    public <T> void getPostByCategory(FirebaseCallback<T> callback) {
        List<String> nestedDoc = new ArrayList<>();

    }

    public <T> void getPostByPoster(FirebaseCallback<T> callback) {
        //implement this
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
            public void onError(Response<List<PostModel>> response) {
                // Fix this logger tagging -KP.
                Logger.info("AAAAAAAAAAAAAAAAAAA", "oops");
            }
        };
        PostModel postModel = new PostModel();
        List<String> nestedDoc = new ArrayList<>();
        postModel.readListDocument(postCallback, nestedDoc, PostModel.class);
    }

    public void initializePostingLists() {
        // Add logic for location stuff -KP.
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

    public ArrayList<PostModel> search(String searchParams, ArrayList<PostModel> posts) {
        String[] params = searchParams.toLowerCase().split(" ");
        ArrayList<PostModel> searchResults = new ArrayList<>();
        for (PostModel posting : posts) {
            if (posting.title.equals(searchParams)) {
                searchResults.add(posting);
            }
        }
        if (!searchResults.isEmpty()) {
            return searchResults;
        }
        for (PostModel posting : posts) {
            String postingTitle = posting.title.toLowerCase();
            List<String> postingKeywords = Arrays.asList(postingTitle.split(" "));
            for (String keyword : params) {
                if (postingKeywords.contains(keyword)) {
                    searchResults.add(posting);
                    break;
                }
            }
        }
        return searchResults;
    }

    public ArrayList<PostModel> filterByEmployers(ArrayList<String> employerIDs, ArrayList<PostModel> posts) {
        ArrayList<PostModel> searchResults = new ArrayList<>();
        for (PostModel posting : posts) {
            if (employerIDs.contains(posting.id.employerId)) {
                searchResults.add(posting);
            }
        }
        return searchResults;
    }

    public ArrayList<PostModel> filterByCategory(ArrayList<String> categories, ArrayList<PostModel> posts) {
        ArrayList<PostModel> searchResults = new ArrayList<>();
        for (PostModel posting : posts) {
            if (categories.contains(posting.category)) {
                searchResults.add(posting);
            }
        }
        return searchResults;
    }

    public ArrayList<PostModel> filterByPayRange(double minPay, double maxPay, ArrayList<PostModel> posts) {
        ArrayList<PostModel> searchResults = new ArrayList<>();
        for (PostModel posting : posts) {
            double pay = Double.parseDouble(posting.pay);
            if (minPay <= pay && pay <= maxPay) {
                searchResults.add(posting);
            }
        }
        return searchResults;
    }

    public ArrayList<PostModel> filterByDuration(String minDuration, String maxDuration, String durationUnit, ArrayList<PostModel> posts) {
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

    private static int getPostDurationHours(String duration, @NonNull String durationUnit) {
        int durationHours = Integer.parseInt(duration);
        int hoursInDay = 24;
        int daysInWeek = 7;
        int daysInMonth = 30;
        switch (durationUnit) {
            case "Hours": break;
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

    public ArrayList<PostModel> filterByUrgency(String urgency, ArrayList<PostModel> posts) {
        ArrayList<PostModel> searchResults = new ArrayList<>();
        if (urgency.equals(InputConstants.URGENCY_TYPES.get(0))) {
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
}
