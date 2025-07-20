/*package com.example.quickcash.unittests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import com.example.quickcash.controllers.DashboardController;
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.lib.DistanceCalculator;

import org.junit.Before;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class JobRadiusFilterUnitTests {

    private DashboardController dashboardController;
    private PostController mockPostController;
    private AuthManager mockAuthManager;
    PostModel post;
    PostModel post1;
    PostModel post2;
    PostModel post3;

    @Before
    public void setup() {
        mockAuthManager = mock(AuthManager.class);
        mockPostController = mock(PostController.class);
       mockPostController = new PostController(mockAuthManager);
    }

    @Test
    public void testDistanceCalculationPlaceholder() {
        // This test will fail until DistanceCalculator.calculateDistance is properly implemented
        // and returns a non-zero, accurate value.
        double distance = DistanceCalculator.calculateDistance(44.6366, -63.5876, 42.6366, -62.5876);
        // Expecting a small non-zero value for same location, or a specific value for known distance
        // For now, it will fail because calculateDistance returns 0.0
        assertTrue("Distance should be greater than 0 for different points or a specific value for same point", distance > 0.0);
    }

    @Test
    public void testFilterJobPostingsByRadius_noJobsFound() {
        // Mock getAllJobPostings to return an empty list
        doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) throws Throwable {
                FirebaseCallback<List<PostModel>> callback = invocation.getArgument(0);
                callback.onSuccess(new Response<>(true, new ArrayList<>(), ResponseTypes.SUCCESS));
                return null;
            }
        }).when(mockPostController).getAllJobPostings(any(FirebaseCallback.class));

        final List<PostModel>[] result = new List[1];
        dashboardController.filterJobPostingsByRadius(new FirebaseCallback<List<PostModel>>() {
            @Override
            public void onSuccess(Response<List<PostModel>> response) {
                result[0] = response.data;
            }

            @Override
            public void onError(Response<List<PostModel>> response) {
                // Not expected to be called in this test
            }
        }, 44.6366, -63.5876, 10.0); // User at Halifax, 10km radius

        assertNotNull(result[0]);
        assertTrue(result[0].isEmpty());
    }

    @Test
    public void testFilterJobPostingsByRadius_jobsWithinRadius() {
        // Mock getAllJobPostings to return jobs, some within radius, some outside
        doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) throws Throwable {
                FirebaseCallback<List<PostModel>> callback = invocation.getArgument(0);
                List<PostModel> allJobs = new ArrayList<>();

                PostModel job1 = new PostModel(); // Within 5km of Halifax
                job1.latitude = 44.6366;
                job1.longitude = -63.5876;
                allJobs.add(job1);

                PostModel job2 = new PostModel(); // Far away
                job2.latitude = 45.0;
                job2.longitude = -64.0;
                allJobs.add(job2);

                PostModel job3 = new PostModel(); // Within 1km of Halifax
                job3.latitude = 44.6366;
                job3.longitude = -63.5876;
                allJobs.add(job3);

                callback.onSuccess(new Response<>(true, allJobs, ResponseTypes.SUCCESS));
                return null;
            }
        }).when(mockPostController).getAllJobPostings(any(FirebaseCallback.class));

        final List<PostModel>[] result = new List[1];
        dashboardController.filterJobPostingsByRadius(new FirebaseCallback<List<PostModel>>() {
            @Override
            public void onSuccess(Response<List<PostModel>> response) {
                result[0] = response.data;
            }

            @Override
            public void onError(Response<List<PostModel>> response) {
                // Not expected to be called
            }
        }, 44.6366, -63.5876, 5.0); // User at Halifax, 5km radius

        assertNotNull(result[0]);
        // This test will fail because DistanceCalculator.calculateDistance returns 0.0,
        // making all jobs appear within radius if their lat/lon are not 0.0.
        // Once DistanceCalculator is implemented, it should correctly filter.
        assertEquals("Should find 2 jobs within 5km radius (job1 and job3)", 2, result[0].size());
    }

    @Test
    public void testFilterJobPostingsByRadius_noLocationDataForJob() {
        // Mock getAllJobPostings to return jobs without location data
        doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) throws Throwable {
                FirebaseCallback<List<PostModel>> callback = invocation.getArgument(0);
                List<PostModel> allJobs = new ArrayList<>();

                PostModel job1 = new PostModel(); // No location set (lat/lon are 0.0 by default)
                allJobs.add(job1);

                callback.onSuccess(new Response<>(true, allJobs, ResponseTypes.SUCCESS));
                return null;
            }
        }).when(mockPostController).getAllJobPostings(any(FirebaseCallback.class));

        final List<PostModel>[] result = new List[1];
        dashboardController.filterJobPostingsByRadius(new FirebaseCallback<List<PostModel>>() {
            @Override
            public void onSuccess(Response<List<PostModel>> response) {
                result[0] = response.data;
            }

            @Override
            public void onError(Response<List<PostModel>> response) {
                // Not expected to be called
            }
        }, 44.6366, -63.5876, 10.0);

        assertNotNull(result[0]);
        assertTrue("Jobs without location data should not be included in filtered results", result[0].isEmpty());
    }

    @Test
    public void testFilterJobPostingsByRadius_getAllJobPostingsError() {
        // Mock getAllJobPostings to return an error
        doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) throws Throwable {
                FirebaseCallback<List<PostModel>> callback = invocation.getArgument(0);
                callback.onError(new Response<>(false, null, ResponseTypes.SERVER_ERROR));
                return null;
            }
        }).when(mockPostController).getAllJobPostings(any(FirebaseCallback.class));

        final boolean[] onErrorCalled = {false};
        dashboardController.filterJobPostingsByRadius(new FirebaseCallback<List<PostModel>>() {
            @Override
            public void onSuccess(Response<List<PostModel>> response) {
                // Not expected to be called
            }

            @Override
            public void onError(Response<List<PostModel>> response) {
                onErrorCalled[0] = true;
                assertEquals(ResponseTypes.SERVER_ERROR, response.message);
            }
        }, 44.6366, -63.5876, 10.0);

        assertTrue("onError should be called when getAllJobPostings fails", onErrorCalled[0]);
    }
}
*/