package com.example.quickcash.activities;

import android.content.Context;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import com.example.quickcash.R;
import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.EnvironmentSettings;
import com.example.quickcash.utils.lib.Logger;
import com.example.quickcash.utils.validation.PostValidation;

import java.time.Month;
import java.util.ArrayList;
import java.util.List;
public class PostingDetails extends RunApp{
    public void setCurrentPost(PostModel mockPost) {
    }

    private void dependencyInjection() {

    }
    public void dependencyInjection(PostController controller, PostValidation validator) {
        //Allows mocked dependency for testing
        this.controller = controller;
        this.validator = validator;
    }
    public void setMockPostModel(PostModel mockPost) {
        this.post = mockPost;
    }


    public void setRoleIsEmployer(boolean b) {
    }

    public void handleCompletePressed() {
    }

    public void handleDeletePressed() {
    }

    public void renderUI(PostModel mockPost) {
    }

    public void setMockUserModel(UserModel mockUser) {
    }
}
