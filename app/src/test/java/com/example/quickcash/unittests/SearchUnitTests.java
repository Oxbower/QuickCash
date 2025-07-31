package com.example.quickcash.unittests;

import static com.example.quickcash.utils.constants.FieldConstants.DURATION_UNITS;
import static org.junit.Assert.assertEquals;

import com.example.quickcash.controllers.PostController;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.TestConstants.JobPost1;
import com.example.quickcash.utils.constants.TestConstants.JobPost2;
import com.example.quickcash.utils.constants.TestConstants.JobPost3;
import com.example.quickcash.utils.constants.TestConstants.JobPost4;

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
    public List<PostModel> searchPost4;
    public List<PostModel> posts3and4;
    public List<PostModel> postNearToUser;
    double userLat;
    double userLon;

    @Before
    public void setup() {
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
            post1.setEmployerID(JobPost1.POSTER_ID);
            post1.setEmployerName(JobPost1.POSTER_NAME);
            post1.setLatitude(44.651070);
            post1.setLongitude(-63.582687);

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
            post2.setEmployerID(JobPost2.POSTER_ID);
            post2.setEmployerName(JobPost2.POSTER_NAME);
            post2.setLatitude(44.4933);
            post2.setLongitude(-63.915096);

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
            post3.setEmployerID(JobPost3.POSTER_ID);
            post3.setEmployerName(JobPost3.POSTER_NAME);
            post3.setLatitude(45.36685);
            post3.setLongitude(-63.26538);

            PostModel post4 = new PostModel();
            post4.setPostModel(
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
            post4.setEmployerID(JobPost4.POSTER_ID);
            post4.setEmployerName(JobPost4.POSTER_NAME);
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
            postNearToUser = Arrays.asList(post1,post4);
    }

    @Test
    public void ifFilteredByJobPoster1() {
        mockController = new PostController(null);
        mockController.allPosts.addAll(storedPosts);
        mockController.initializePostingLists();
        ArrayList<String> employers1 = new ArrayList<>();
        ArrayList<String> employers2 = new ArrayList<>();
        employers1.add(JobPost1.POSTER_ID);
        employers2.add(JobPost2.POSTER_ID);
        assertEquals(jobPoster1Posts, mockController.filterByEmployers(employers1, mockController.openPosts));
        assertEquals(jobPoster2Posts, mockController.filterByEmployers(employers2, mockController.openPosts));
    }

    @Test
    public void ifFilteredByBabysitting() {
        mockController = new PostController(null);
        mockController.allPosts.addAll(storedPosts);
        mockController.initializePostingLists();
        ArrayList<String> cat1 = new ArrayList<>();
        ArrayList<String> cat2 = new ArrayList<>();
        cat1.add(FieldConstants.JOB_CATEGORIES.BABYSITTING);
        cat2.add(FieldConstants.JOB_CATEGORIES.MANUAL_LABOUR);
        assertEquals(babysittingPosts, mockController.filterByCategory(cat1, mockController.openPosts));
        assertEquals(emptyPosts, mockController.filterByCategory(cat2, mockController.openPosts));
    }

    @Test
    public void ifFilteredByPay() {
        mockController = new PostController(null);
        mockController.allPosts.addAll(storedPosts);
        mockController.initializePostingLists();
        assertEquals(pay200to400, mockController.filterByPayRange(200, 400, mockController.openPosts));
    }

    @Test
    public void ifFilteredByDuration() {
        mockController = new PostController(null);
        mockController.allPosts.addAll(storedPosts);
        mockController.initializePostingLists();
        assertEquals(duration1to30Days, mockController.filterByDurationRange(1, 30, DURATION_UNITS.DAYS, mockController.openPosts));
    }

    @Test
    public void ifFilteredByHighUrgency() {
        mockController = new PostController(null);
        mockController.allPosts.addAll(storedPosts);
        mockController.initializePostingLists();
        assertEquals(highPosts, mockController.filterByUrgency(FieldConstants.URGENCY_TYPES.HIGH, mockController.openPosts));
    }

    @Test
    public void ifSearchForPost4() {
        mockController = new PostController(null);
        mockController.allPosts.addAll(storedPosts);
        mockController.initializePostingLists();
        assertEquals(searchPost4, mockController.search(JobPost4.TITLE));
    }

    @Test
    public void ifSearchForPosts3and4() {
        mockController = new PostController(null);
        mockController.allPosts.addAll(storedPosts);
        mockController.initializePostingLists();
        assertEquals(posts3and4, mockController.search("Test Job Post"));
    }

    @Test
    public void ifSearchByRadius(){
        mockController = new PostController(null);
        mockController.allPosts.addAll(storedPosts);
        mockController.initializePostingLists();
        assertEquals(postNearToUser, mockController.filterByRadius(userLat, userLon, 1, mockController.openPosts));
    }
}
