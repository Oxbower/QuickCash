/*package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.allOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.location.Location;
import android.util.Log;
import android.view.View;

import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.quickcash.R;
import com.example.quickcash.activities.Dashboard;
import com.example.quickcash.controllers.DashboardController;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.LocationServices;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class JobRadiusFilterEspressoTests {

    @Rule
    public ActivityScenarioRule<Dashboard> activity = new ActivityScenarioRule<>(Dashboard.class);

    private DashboardController mockDashboardController;
    private UserController mockUserController;
    private AuthManager mockAuthManager;
    private LocationServices mockLocationServices;

    private UserModel fakeEmployeeUser;
    private String noJobPostingsMessage;

    @Before
    public void setup() throws Exception {
        try {
            noJobPostingsMessage = InstrumentationRegistry.getInstrumentation().getTargetContext().getString(R.string.no_job_postings_available);

            mockDashboardController = mock(DashboardController.class);
            mockUserController = mock(UserController.class);
            mockAuthManager = mock(AuthManager.class);
            mockLocationServices = mock(LocationServices.class);

            when(mockAuthManager.getUID()).thenReturn("123456789");

            fakeEmployeeUser = new UserModel();
            fakeEmployeeUser.setUserModel(
                    TestConstants.ValidUser.EMAIL,
                    TestConstants.ValidUser.PASSWORD,
                    TestConstants.ValidUser.NAME,
                    TestConstants.ValidUser.PHONE_NUMBER,
                    TestConstants.ValidUser.ROLE_EMPLOYEE);
            fakeEmployeeUser.setAuthManager(mockAuthManager);

            // Mock getCurrentUser and getUser for DashboardController
            final UserModel[] storedUser = new UserModel[1];
            doAnswer(invoke -> {
                storedUser[0] = invoke.getArgument(0);
                return null;
            }).when(mockDashboardController).setCurrentUser(any(UserModel.class));
            when(mockDashboardController.getUserName()).thenAnswer(invoke -> storedUser[0].name);
            when(mockDashboardController.getUserRole()).thenAnswer(invoke -> storedUser[0].role);
            when(mockDashboardController.getCurrentUser()).thenAnswer(invoke -> storedUser[0]);

            doAnswer(invoke -> {
                FirebaseCallback<UserModel> callback = invoke.getArgument(0);
                callback.onSuccess(new Response<>(true, fakeEmployeeUser, ResponseTypes.SUCCESS));
                return null;
            }).when(mockDashboardController).getUser(any(FirebaseCallback.class));

            // Mock LocationServices.getCurrentLocation to return a dummy location
            doAnswer(invocation -> {
                FirebaseCallback<Location> callback = invocation.getArgument(0);
                Location dummyLocation = new Location("mock");
                dummyLocation.setLatitude(44.6366); // Example Halifax coordinates
                dummyLocation.setLongitude(-63.5876);
                callback.onSuccess(new Response<>(true, dummyLocation, ResponseTypes.SUCCESS));
                return null;
            }).when(mockLocationServices).getCurrentLocation(any(FirebaseCallback.class));


            activity.getScenario().onActivity(activity -> {
                activity.dependencyInjection(mockAuthManager, mockDashboardController, mockUserController);
                activity.locationService = mockLocationServices;
                activity.onLoad();
            });

        } catch (Exception e) {
            Log.e(EnvironmentConstants.ESPRESSO_TAG, "Failed to instantiate mocks for JobRadiusFilterEspressoTests. Aborting...", e);
            throw new Exception(String.format("Job radius filter espresso test aborted; mock failed, %s.", e));
        }
    }

    @Test
    public void checkIfRadiusFilterUIExists() {
        onView(withId(R.id.radiusFilterSection)).check(matches(isDisplayed()));
        onView(withId(R.id.radiusSpinner)).check(matches(isDisplayed()));
        onView(withId(R.id.applyRadiusFilterButton)).check(matches(isDisplayed()));
        onView(withId(R.id.noJobPostingsMessage)).check(matches(ViewMatchers.withEffectiveVisibility(ViewMatchers.Visibility.GONE))); // Should be hidden initially
    }

    @Test
    public void testSelectRadiusAndApplyFilter() {
        // Mock the filterJobPostingsByRadius to return some data
        doAnswer(invocation -> {
            FirebaseCallback<List<PostModel>> callback = invocation.getArgument(0);
            double userLat = invocation.getArgument(1);
            double userLon = invocation.getArgument(2);
            double radiusKm = invocation.getArgument(3);

            // Create dummy posts
            PostModel post1 = new PostModel();
            post1.title = "Job within 5km";
            post1.address = "123 Main St";
            post1.latitude = 44.6366; // Close to user
            post1.longitude = -63.5876;

            callback.onSuccess(new Response<>(true, Arrays.asList(post1), ResponseTypes.SUCCESS));
            return null;
        }).when(mockDashboardController).filterJobPostingsByRadius(any(FirebaseCallback.class), anyDouble(), anyDouble(), anyDouble());

        // Select a radius (e.g., "5 km")
        onView(withId(R.id.radiusSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("5 km"))).perform(click());

        // Click the apply filter button
        onView(withId(R.id.applyRadiusFilterButton)).perform(click());

        // Verify that filterJobPostingsByRadius was called with the correct parameters
        // The exact userLat/Lon will come from mockLocationServices, radius from spinner
        verify(mockDashboardController).filterJobPostingsByRadius(any(FirebaseCallback.class), eq(44.6366), eq(-63.5876), eq(5.0));

        // Verify that the job content is displayed (assuming it will be populated)
        onView(withId(R.id.activeJobsContent)).check(matches(isDisplayed()));
        onView(withId(R.id.noJobPostingsMessage)).check(matches(ViewMatchers.withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
    }

    @Test
    public void testNoJobPostingsMessageDisplayedWhenNoJobs() {
        // Mock the filterJobPostingsByRadius to return an empty list
        doAnswer(invocation -> {
            FirebaseCallback<List<PostModel>> callback = invocation.getArgument(0);
            callback.onSuccess(new Response<>(true, new ArrayList<>(), ResponseTypes.SUCCESS));
            return null;
        }).when(mockDashboardController).filterJobPostingsByRadius(any(FirebaseCallback.class), anyDouble(), anyDouble(), anyDouble());

        // Select a radius (e.g., "10 km")
        onView(withId(R.id.radiusSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("10 km"))).perform(click());

        // Click the apply filter button
        onView(withId(R.id.applyRadiusFilterButton)).perform(click());

        // Verify that the "no job postings available" message is displayed
        onView(withId(R.id.noJobPostingsMessage)).check(matches(isDisplayed()));
        onView(withId(R.id.noJobPostingsMessage)).check(matches(withText(noJobPostingsMessage)));

        // Verify that the job content area is hidden
        onView(withId(R.id.activeJobsContent)).check(matches(ViewMatchers.withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
    }

    @Test
    public void testJobPostingsRefreshOnNewRadiusSelection() {
        // Scenario 1: Initial filter returns jobs
        doAnswer(invocation -> {
            FirebaseCallback<List<PostModel>> callback = invocation.getArgument(0);
            PostModel post1 = new PostModel();
            post1.title = "Job within 5km";
            post1.address = "123 Main St";
            post1.latitude = 44.6366;
            post1.longitude = -63.5876;
            callback.onSuccess(new Response<>(true, Arrays.asList(post1), ResponseTypes.SUCCESS));
            return null;
        }).when(mockDashboardController).filterJobPostingsByRadius(any(FirebaseCallback.class), anyDouble(), anyDouble(), eq(5.0));

        onView(withId(R.id.radiusSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("5 km"))).perform(click());
        onView(withId(R.id.applyRadiusFilterButton)).perform(click());
        onView(withId(R.id.activeJobsContent)).check(matches(isDisplayed()));
        onView(withId(R.id.noJobPostingsMessage)).check(matches(ViewMatchers.withEffectiveVisibility(ViewMatchers.Visibility.GONE)));

        // Scenario 2: Change radius, and now no jobs are found
        doAnswer(invocation -> {
            FirebaseCallback<List<PostModel>> callback = invocation.getArgument(0);
            callback.onSuccess(new Response<>(true, new ArrayList<>(), ResponseTypes.SUCCESS));
            return null;
        }).when(mockDashboardController).filterJobPostingsByRadius(any(FirebaseCallback.class), anyDouble(), anyDouble(), eq(1.0)); // New radius

        onView(withId(R.id.radiusSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("1 km"))).perform(click()); // Select a different radius
        onView(withId(R.id.applyRadiusFilterButton)).perform(click());

        // Verify that the "no job postings available" message is now displayed
        onView(withId(R.id.noJobPostingsMessage)).check(matches(isDisplayed()));
        onView(withId(R.id.noJobPostingsMessage)).check(matches(withText(noJobPostingsMessage)));
        onView(withId(R.id.activeJobsContent)).check(matches(ViewMatchers.withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
    }
}
*/