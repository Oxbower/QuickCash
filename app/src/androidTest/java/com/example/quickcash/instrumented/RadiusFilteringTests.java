package com.example.quickcash.instrumented;

import static com.example.quickcash.utils.constants.FieldConstants.DURATION_UNITS;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;

import com.example.quickcash.controllers.PostController;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.constants.TestConstants.JobPost1;
import com.example.quickcash.utils.constants.TestConstants.JobPost2;
import com.example.quickcash.utils.constants.TestConstants.JobPost3;
import com.example.quickcash.utils.constants.TestConstants.JobPost4;
import com.example.quickcash.utils.firebase.AuthManager;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RadiusFilteringTests {
    public PostController mockController;
    public AuthManager mockAuthManager;

    public List<PostModel> emptyPosts;
    public List<PostModel> storedPosts;
    public List<PostModel> jobPoster1Posts;
    public List<PostModel> jobPoster2Posts;
    public List<PostModel> babysittingPosts;
    public List<PostModel> pay200to400;
    public List<PostModel> duration1to30Days;
    public List<PostModel> highPosts;
    public List<PostModel> searchPost4;
    public List<PostModel> posts3and4;
    public List<PostModel> postNearToUser;
    public List<PostModel> postNearToUserWithin20km;
    public List<PostModel> postNearToUserWithin50km;

    double userLat;
    double userLon;

    @Before
    public void setup() {
        mockAuthManager = mock(AuthManager.class);

        PostModel post1 = new PostModel();
        post1.setPostModel(
                TestConstants.JobPost1.TITLE,
                TestConstants.JobPost1.ADDRESS,
                TestConstants.JobPost1.DURATION,
                TestConstants.JobPost1.DURATION_UNIT,
                TestConstants.JobPost1.RATE,
                TestConstants.JobPost1.PAY,
                TestConstants.JobPost1.DESCRIPTION,
                TestConstants.JobPost1.JOB_TYPE,
                TestConstants.JobPost1.START_DATE,
                TestConstants.JobPost1.URGENCY);
        post1.setEmployerID(TestConstants.JobPost1.POSTER_ID);
        post1.setEmployerName(TestConstants.JobPost1.POSTER_NAME);
        post1.setLatitude(44.651070);
        post1.setLongitude(-63.582687);

        PostModel post2 = new PostModel();
        post2.setPostModel(
                TestConstants.JobPost2.TITLE,
                TestConstants.JobPost2.ADDRESS,
                TestConstants.JobPost2.DURATION,
                TestConstants.JobPost2.DURATION_UNIT,
                TestConstants.JobPost2.RATE,
                TestConstants.JobPost2.PAY,
                TestConstants.JobPost2.DESCRIPTION,
                TestConstants.JobPost2.JOB_TYPE,
                TestConstants.JobPost2.START_DATE,
                TestConstants.JobPost2.URGENCY);
        post2.setEmployerID(TestConstants.JobPost2.POSTER_ID);
        post2.setEmployerName(TestConstants.JobPost2.POSTER_NAME);
        post2.setLatitude(44.4933);
        post2.setLongitude(-63.915096);

        PostModel post3 = new PostModel();
        post3.setPostModel(
                TestConstants.JobPost3.TITLE,
                TestConstants.JobPost3.ADDRESS,
                TestConstants.JobPost3.DURATION,
                TestConstants.JobPost3.DURATION_UNIT,
                TestConstants.JobPost3.RATE,
                TestConstants.JobPost3.PAY,
                TestConstants.JobPost3.DESCRIPTION,
                TestConstants.JobPost3.JOB_TYPE,
                TestConstants.JobPost3.START_DATE,
                TestConstants.JobPost3.URGENCY);
        post3.setEmployerID(TestConstants.JobPost3.POSTER_ID);
        post3.setEmployerName(TestConstants.JobPost3.POSTER_NAME);
        post3.setLatitude(45.36685);
        post3.setLongitude(-63.26538);

        PostModel post4 = new PostModel();
        post4.setPostModel(
                TestConstants.JobPost4.TITLE,
                TestConstants.JobPost4.ADDRESS,
                TestConstants.JobPost4.DURATION,
                TestConstants.JobPost4.DURATION_UNIT,
                TestConstants.JobPost4.RATE,
                TestConstants.JobPost4.PAY,
                TestConstants.JobPost4.DESCRIPTION,
                TestConstants.JobPost4.JOB_TYPE,
                TestConstants.JobPost4.START_DATE,
                TestConstants.JobPost4.URGENCY);
        post4.setEmployerID(TestConstants.JobPost4.POSTER_ID);
        post4.setEmployerName(TestConstants.JobPost4.POSTER_NAME);
        post4.setLatitude(44.6487635);
        post4.setLongitude(-63.5752387);

        emptyPosts = new ArrayList<>();
        storedPosts = Arrays.asList(post1, post2, post3, post4);

        jobPoster1Posts = Arrays.asList(post1, post3);
        jobPoster2Posts = List.of(post2);
        babysittingPosts = Arrays.asList(post1, post2);
        pay200to400 = List.of(post3);
        duration1to30Days = Arrays.asList(post2, post3);
        highPosts = Arrays.asList(post3, post4);
        searchPost4 = List.of(post4);
        posts3and4 = Arrays.asList(post3, post4);
        userLat = 44.6375234;
        userLon = -63.5872235;
        postNearToUserWithin20km = Arrays.asList(post1, post4);
        postNearToUserWithin50km = Arrays.asList(post1, post2, post4);
    }

    @Test
    public void ifSearchByRadius(){
        mockController = new PostController(mockAuthManager);
        mockController.localPosts.addAll(storedPosts);
        mockController.initializePostingLists();
        assertEquals(postNearToUserWithin20km, mockController.filterByRadius(userLat, userLon, 10, mockController.openPosts));
    }

    @Test
    public void ifSearchByRadius20(){
        mockController = new PostController(mockAuthManager);
        mockController.localPosts.addAll(storedPosts);
        mockController.initializePostingLists();
        assertEquals(postNearToUserWithin20km, mockController.filterByRadius(userLat, userLon, 20, mockController.openPosts));
    }

    @Test
    public void ifSearchByRadius50(){
        mockController = new PostController(mockAuthManager);
        mockController.localPosts.addAll(storedPosts);
        mockController.initializePostingLists();
        assertEquals(postNearToUserWithin50km, mockController.filterByRadius(userLat, userLon, 50, mockController.openPosts));
    }
}
