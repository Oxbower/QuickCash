package com.example.quickcash.unittests;

import static com.example.quickcash.utils.constants.TestConstants.JobPost.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import com.example.quickcash.controllers.PostController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.firebase.DatabaseRaw;
import com.example.quickcash.models.PostModel;

import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class JobNotifUnitTests {
    private UserModel savedPreferences;
    private UserModel noPreferences;
    private PostModel Posts;
    @Before
    public void setup() {
        savedPreferences = 
    }
}
