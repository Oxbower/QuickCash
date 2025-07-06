package com.example.quickcash.controllers;

import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;

public class PostController {
    private AuthManager authManager;

    public PostController(AuthManager authManager) {
        this.authManager = authManager;
    }

    public <T> void createNewPost(FirebaseCallback<T> callback, PostModel post) {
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
        post.genID();
        post.writeDocument(postCallback);
    }

    public <T> void getPostByCategory(FirebaseCallback<T> callback) {
        //implement this
    }

    public <T> void getPostByPoster(FirebaseCallback<T> callback) {
        //implement this
    }


}
