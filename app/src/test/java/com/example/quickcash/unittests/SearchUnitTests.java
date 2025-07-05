package com.example.quickcash.unittests;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import android.util.Log;

import com.example.quickcash.controllers.PostController;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.TestConstants.*;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SearchUnitTests {
    public PostController mockController;

    public List<PostModel> emptyPosts;
    public List<PostModel> storedPosts;
    public List<PostModel> jobPoster1Posts;
    public List<PostModel> jobPoster2Posts;
    public List<PostModel> babysittingPosts;
    public List<PostModel> pay200to400;
    public List<PostModel> duration1to30Days;
    public List<PostModel> highPosts;

    private void mockCallback(List<PostModel> posts) {
        doAnswer(invoke -> {
            FirebaseCallback<List<PostModel>> callback = invoke.getArgument(0);
            callback.onSuccess(new Response<>(true, posts, ResponseTypes.SUCCESS));
            return null;
        }).when(mockController).compilePostingsList(any(FirebaseCallback.class));
    }

    @Before
    public void setup() throws Exception {
        try {
            mockController = mock(PostController.class);

            PostModel post1 = new PostModel();
            post1.setPostModel(
                    JobPost1.TITLE,
                    JobPost1.ADDRESS,
                    JobPost1.DURATION,
                    JobPost1.DURATION_UNIT,
                    JobPost1.RATE,
                    JobPost1.PAY,
                    JobPost1.DESCRIPTION,
                    JobPost1.JOB_TYPE,
                    JobPost1.START_DATE,
                    JobPost1.URGENCY);
            post1.setPosterID(JobPost1.POSTER_ID);
            post1.setPosterName(JobPost1.POSTER_NAME);

            PostModel post2 = new PostModel();
            post2.setPostModel(
                    JobPost2.TITLE,
                    JobPost2.ADDRESS,
                    JobPost2.DURATION,
                    JobPost2.DURATION_UNIT,
                    JobPost2.RATE,
                    JobPost2.PAY,
                    JobPost2.DESCRIPTION,
                    JobPost2.JOB_TYPE,
                    JobPost2.START_DATE,
                    JobPost2.URGENCY);
            post2.setPosterID(JobPost2.POSTER_ID);
            post2.setPosterName(JobPost2.POSTER_NAME);

            PostModel post3 = new PostModel();
            post3.setPostModel(
                    JobPost3.TITLE,
                    JobPost3.ADDRESS,
                    JobPost3.DURATION,
                    JobPost3.DURATION_UNIT,
                    JobPost3.RATE,
                    JobPost3.PAY,
                    JobPost3.DESCRIPTION,
                    JobPost3.JOB_TYPE,
                    JobPost3.START_DATE,
                    JobPost3.URGENCY);
            post3.setPosterID(JobPost3.POSTER_ID);
            post3.setPosterName(JobPost3.POSTER_NAME);

            PostModel post4 = new PostModel();
            post3.setPostModel(
                    JobPost4.TITLE,
                    JobPost4.ADDRESS,
                    JobPost4.DURATION,
                    JobPost4.DURATION_UNIT,
                    JobPost4.RATE,
                    JobPost4.PAY,
                    JobPost4.DESCRIPTION,
                    JobPost4.JOB_TYPE,
                    JobPost4.START_DATE,
                    JobPost4.URGENCY);
            post3.setPosterID(JobPost4.POSTER_ID);
            post3.setPosterName(JobPost4.POSTER_NAME);

            emptyPosts = new ArrayList<>();
            storedPosts = Arrays.asList(post1, post2, post3, post4);
            jobPoster1Posts = Arrays.asList(post1, post3);
            jobPoster2Posts = List.of(post2);
            babysittingPosts = Arrays.asList(post1, post2);
            pay200to400 = List.of(post3);
            duration1to30Days = Arrays.asList(post2, post3);
            highPosts = Arrays.asList(post3, post4);
        } catch (Exception e) {
            Log.e(EnvironmentConstants.UNIT_TAG, "Failed to instantiate post mock controller. Aborting...");
            throw new Exception(String.format("Search unit tests aborted; mock failed, %s.", e));
        }
    }

    @Test
    public void ifNoPostsExist() {
        this.mockCallback(emptyPosts);
        assertEquals(emptyPosts, mockController.compilePostingsList(any(FirebaseCallback.class)));
    }

    @Test
    public void ifPostsExist() {
        this.mockCallback(storedPosts);
        assertEquals(storedPosts, mockController.compilePostingsList(any(FirebaseCallback.class)));
    }

    @Test
    public void ifFilteredByJobPoster1() {
        this.mockCallback(jobPoster1Posts);
        assertEquals(jobPoster1Posts, mockController.compilePostingsList(any(FirebaseCallback.class)));
    }

    @Test
    public void ifFilteredByJobPoster2() {
        this.mockCallback(jobPoster2Posts);
        assertEquals(jobPoster2Posts, mockController.compilePostingsList(any(FirebaseCallback.class)));
    }

    @Test
    public void ifFilteredByBabysitting() {
        this.mockCallback(babysittingPosts);
        assertEquals(babysittingPosts, mockController.compilePostingsList(any(FirebaseCallback.class)));
    }

    @Test
    public void ifFilteredByManualLabour() {
        this.mockCallback(emptyPosts);
        assertEquals(emptyPosts, mockController.compilePostingsList(any(FirebaseCallback.class)));
    }

    @Test
    public void ifFilteredByPay() {
        this.mockCallback(pay200to400);
        assertEquals(pay200to400, mockController.compilePostingsList(any(FirebaseCallback.class)));
    }

    @Test
    public void ifFilteredByDuration() {
        this.mockCallback(duration1to30Days);
        assertEquals(duration1to30Days, mockController.compilePostingsList(any(FirebaseCallback.class)));
    }

    @Test
    public void ifFilteredByHighUrgency() {
        this.mockCallback(highPosts);
        assertEquals(highPosts, mockController.compilePostingsList(any(FirebaseCallback.class)));
    }
}
