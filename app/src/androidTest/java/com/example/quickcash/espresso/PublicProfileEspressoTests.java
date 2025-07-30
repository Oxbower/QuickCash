package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash.R;
import com.example.quickcash.activities.Dashboard;
import com.example.quickcash.activities.PublicProfile;
import com.example.quickcash.controllers.DashboardController;
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.validation.DashboardValidation;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class PublicProfileEspressoTests {
    @Rule
    public ActivityScenarioRule<PublicProfile> publicProfileActivity = new ActivityScenarioRule<PublicProfile>(PublicProfile.class);



    private DashboardController mockDashboardController;
    private AuthManager mockAuthManager;
    private PostController mockPostController;
    public UserModel fakeEmployeeUser;
    public UserModel fakeEmployerUser;
    public DashboardValidation dashboardValidation;

    private void mockCallback(UserModel user, List<PostModel> posts) {
        doAnswer(invoke -> {
            FirebaseCallback<UserModel> callback = invoke.getArgument(0);
            callback.onSuccess(new Response<>(true, user, ResponseTypes.SUCCESS));
            return null;
        }).when(mockDashboardController).getUser(any(FirebaseCallback.class));

        doAnswer(invoke -> {
            FirebaseCallback<List<PostModel>> callback = invoke.getArgument(0);
            callback.onSuccess(new Response<>(true, null, ResponseTypes.SUCCESS));
            return null;
        }).when(mockPostController).compilePostingsList(any(FirebaseCallback.class));

        doAnswer(invoke -> {
            FirebaseCallback<List<PostModel>> callback = invoke.getArgument(1);
            callback.onSuccess(new Response<>(true, null, ResponseTypes.SUCCESS));
            return null;
        }).when(mockPostController).getPostByPoster(any(), any(FirebaseCallback.class));

        doAnswer(invoke -> {
            FirebaseCallback<List<PostModel>> callback = invoke.getArgument(1);
            callback.onSuccess(new Response<>(true, posts, ResponseTypes.SUCCESS));
            return null;
        }).when(mockPostController).getCompletedJobsByEmployee(any(), any(FirebaseCallback.class));
    }

    private void setCurrentUser(UserModel[] storedUser) {
        doAnswer(invoke -> {
            storedUser[0] = invoke.getArgument(0);
            return null;
        }).when(mockDashboardController).setCurrentUser(any(UserModel.class));
    }

    private void setMockUser(UserModel[] storedUser) {
        when(mockAuthManager.getUID()).thenReturn(TestConstants.ValidUser.UID);
        when(mockAuthManager.getUserModel()).thenReturn(storedUser[0]);
        when(mockDashboardController.getUserName()).thenReturn(TestConstants.ValidUser.NAME);

    }

    private void mockUserCallback(UserModel user) {
        doAnswer(invoke -> {
            FirebaseCallback<UserModel> callback = invoke.getArgument(0);
            callback.onSuccess(new Response<>(true, user, ResponseTypes.SUCCESS));
            return null;
        }).when(user).readDocument(any(FirebaseCallback.class), any(List.class), any());
    }

    @Before
    public void setup() throws Exception {
        try {
            dashboardValidation = new DashboardValidation();

            mockDashboardController = mock(DashboardController.class);
            mockPostController = mock(PostController.class);

            mockAuthManager = mock(AuthManager.class);
            when(mockAuthManager.getUID()).thenReturn(TestConstants.ValidUser.UID);

            fakeEmployeeUser = mock(UserModel.class);
            fakeEmployerUser = mock(UserModel.class);

            fakeEmployerUser.email = TestConstants.ValidUser.EMAIL;
            fakeEmployerUser.password = TestConstants.ValidUser.PASSWORD;
            fakeEmployerUser.name = TestConstants.ValidUser.NAME;
            fakeEmployerUser.phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
            fakeEmployerUser.role = TestConstants.ValidUser.ROLE_EMPLOYER;

            fakeEmployeeUser.email = TestConstants.ValidUser.EMAIL;
            fakeEmployeeUser.password = TestConstants.ValidUser.PASSWORD;
            fakeEmployeeUser.name = TestConstants.ValidUser.NAME;
            fakeEmployeeUser.phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
            fakeEmployeeUser.role = TestConstants.ValidUser.ROLE_EMPLOYEE;

            fakeEmployerUser.setAuthManager(mockAuthManager);
            fakeEmployeeUser.setAuthManager(mockAuthManager);

            List<PostModel> posts = getPosts();

            final UserModel[] storedUser = new UserModel[1];
            storedUser[0] = fakeEmployeeUser;
            this.setCurrentUser(storedUser);
            this.mockCallback(fakeEmployeeUser, posts);
            setMockUser(storedUser);
            publicProfileActivity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockPostController, mockDashboardController, TestConstants.ValidUser.UID, fakeEmployeeUser));
        } catch (Exception e) {
            Log.e(EnvironmentConstants.ESPRESSO_TAG, "Failed to instantiate dashboard mock controller. Aborting...");
            throw new Exception(String.format("Public profile espresso test aborted; mock failed, %s.", e));
        }
    }

    @NonNull
    private static List<PostModel> getPosts() {
        PostModel post = new PostModel();
        post.setPostModel(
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
        post.setEmployerID(TestConstants.JobPost1.POSTER_ID);
        post.setEmployerName(TestConstants.JobPost1.POSTER_NAME);
        List<PostModel> posts = new ArrayList<>();
        posts.add(post);
        return posts;
    }

    @Test
    public void checkUIExistsForEmployeePublicProfile() {
        this.mockCallback(fakeEmployeeUser, getPosts());
        mockUserCallback(fakeEmployeeUser);
        publicProfileActivity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockPostController, mockDashboardController, TestConstants.ValidUser.UID, fakeEmployeeUser));

        onView(withId(R.id.topBar)).check(matches(isDisplayed()));
        onView(withId(R.id.appLogo)).check(matches(isDisplayed()));
        onView(withId(R.id.bottomBar)).check(matches(isDisplayed()));
        onView(withId(R.id.homeButton)).check(matches(isDisplayed()));
        onView(withId(R.id.profileButton)).check(matches(isDisplayed()));
        onView(withId(R.id.postingsButton)).check(matches(isDisplayed()));
        onView(withId(R.id.totalIncomeContainer)).check(matches(isDisplayed()));
        onView(withId(R.id.accountName)).check(matches(isDisplayed()));
        onView(withId(R.id.userPicture)).check(matches(isDisplayed()));
        onView(withId(R.id.userRating)).check(matches(isDisplayed()));
        onView(withId(R.id.pastJobs)).check(matches(isDisplayed()));
        onView(withId(R.id.addFavouritesButton)).check(matches(isDisplayed()));
    }

    @Test
    public void checkUIExistsForEmployerPublicProfile() {
        this.mockCallback(fakeEmployerUser, getPosts());
        publicProfileActivity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockPostController, mockDashboardController, TestConstants.ValidUser.UID, fakeEmployerUser));

        onView(withId(R.id.topBar)).check(matches(isDisplayed()));
        onView(withId(R.id.appLogo)).check(matches(isDisplayed()));
        onView(withId(R.id.bottomBar)).check(matches(isDisplayed()));
        onView(withId(R.id.homeButton)).check(matches(isDisplayed()));
        onView(withId(R.id.profileButton)).check(matches(isDisplayed()));
        onView(withId(R.id.postingsButton)).check(matches(isDisplayed()));
        onView(withId(R.id.accountName)).check(matches(isDisplayed()));
        onView(withId(R.id.userPicture)).check(matches(isDisplayed()));
        onView(withId(R.id.userRating)).check(matches(isDisplayed()));
        onView(withId(R.id.pastJobs)).check(matches(isDisplayed()));
        onView(withId(R.id.addFavouritesButton)).check(matches(isDisplayed()));
    }

    @Test
    public void checkAddToFavouritesButtonForEmployee() {
        this.mockCallback(fakeEmployeeUser, getPosts());
        publicProfileActivity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockPostController, mockDashboardController, TestConstants.ValidUser.UID, fakeEmployeeUser));

        onView(withId(R.id.addFavouritesButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.EMPLOYEE_ADDED_TO_FAVOURITES)));
        onView(withId(R.id.statusLabel)).check(matches(isDisplayed()));
    }

    @Test
    public void checkAddToFavouritesButtonForEmployer() {
        this.mockCallback(fakeEmployerUser, getPosts());
        publicProfileActivity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockPostController, mockDashboardController, TestConstants.ValidUser.UID, fakeEmployerUser));

        onView(withId(R.id.addFavouritesButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.EMPLOYER_ADDED_TO_FAVOURITES)));
        onView(withId(R.id.statusLabel)).check(matches(isDisplayed()));
    }
}