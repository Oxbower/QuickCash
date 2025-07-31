package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.hamcrest.CoreMatchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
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
import com.example.quickcash.controllers.FavouriteController;
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.FavouriteModel;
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
    private FavouriteController mockFavouriteController;
    private AuthManager mockAuthManager;
    private PostController mockPostController;
    public UserModel fakeEmployeeUser;
    public UserModel fakeEmployerUser;
    public FavouriteModel mockFavourite;
    public DashboardValidation dashboardValidation;

    private void mockCallback(UserModel user, List<PostModel> posts, FavouriteModel favouriteModel) {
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
            callback.onSuccess(new Response<>(true, posts, ResponseTypes.SUCCESS));
            return null;
        }).when(mockPostController).getPostByPoster(any(), any(FirebaseCallback.class));

        doAnswer(invoke -> {
            FirebaseCallback<List<PostModel>> callback = invoke.getArgument(1);
            callback.onSuccess(new Response<>(true, posts, ResponseTypes.SUCCESS));
            return null;
        }).when(mockPostController).getCompletedJobsByEmployee(any(), any(FirebaseCallback.class));

        doAnswer(invoke -> {
            FirebaseCallback<FavouriteModel> callback = invoke.getArgument(0);
            callback.onSuccess(new Response<>(true, favouriteModel, ResponseTypes.SUCCESS));
            return null;
        }).when(mockFavouriteController).getFavourites(any(FirebaseCallback.class), any());

        doAnswer(invoke -> {
            FirebaseCallback<FavouriteModel> callback = invoke.getArgument(1);
            callback.onSuccess(new Response<>(true, null, ResponseTypes.SUCCESS));
            return null;
        }).when(mockFavouriteController).addToFavourites(anyString(), any(FirebaseCallback.class));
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
        when(mockDashboardController.getUserRole()).thenReturn(storedUser[0].role);
        when(mockDashboardController.getUserName()).thenReturn(TestConstants.ValidUser.NAME);
        when(mockDashboardController.getIncome()).thenReturn(TestConstants.ValidUser.TOTAL_INCOME);
        when(storedUser[0].getPercentPositive()).thenReturn(TestConstants.UserRatingConstants.positiveUserRating);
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
            mockFavouriteController = mock(FavouriteController.class);

            mockAuthManager = mock(AuthManager.class);
            when(mockAuthManager.getUID()).thenReturn(TestConstants.ValidUser.UID);

            fakeEmployeeUser = mock(UserModel.class);
            fakeEmployerUser = mock(UserModel.class);

            fakeEmployerUser.email = TestConstants.ValidUser.EMAIL;
            fakeEmployerUser.password = TestConstants.ValidUser.PASSWORD;
            fakeEmployerUser.name = TestConstants.ValidUser.NAME;
            fakeEmployerUser.phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
            fakeEmployerUser.role = TestConstants.ValidUser.ROLE_EMPLOYER;
            fakeEmployerUser.upRatings = TestConstants.ValidUser.UP_RATINGS;
            fakeEmployerUser.downRatings = TestConstants.ValidUser.DOWN_RATINGS;

            fakeEmployeeUser.email = TestConstants.ValidUser.EMAIL;
            fakeEmployeeUser.password = TestConstants.ValidUser.PASSWORD;
            fakeEmployeeUser.name = TestConstants.ValidUser.NAME;
            fakeEmployeeUser.phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
            fakeEmployeeUser.role = TestConstants.ValidUser.ROLE_EMPLOYEE;
            fakeEmployeeUser.upRatings = TestConstants.ValidUser.UP_RATINGS;
            fakeEmployeeUser.downRatings = TestConstants.ValidUser.DOWN_RATINGS;

            fakeEmployerUser.setAuthManager(mockAuthManager);
            fakeEmployeeUser.setAuthManager(mockAuthManager);

            List<String> favouriteUsers = new ArrayList<>();
            favouriteUsers.add(TestConstants.ValidUser.UID);
            mockFavourite = mock(FavouriteModel.class);
            mockFavourite.favouriteUsers = favouriteUsers;

            updateMockCallbacks(fakeEmployeeUser);
            publicProfileActivity.getScenario().onActivity(
                    activity -> activity.dependencyInjection(mockAuthManager, mockFavouriteController, mockPostController, mockDashboardController, TestConstants.ValidUser.UID, fakeEmployeeUser)
            );
        } catch (Exception e) {
            Log.e(EnvironmentConstants.ESPRESSO_TAG, "Failed to instantiate dashboard mock controller. Aborting...");
            throw new Exception(String.format("Public profile espresso test aborted; mock failed, %s.", e));
        }
    }

    private void updateMockCallbacks (UserModel user) {
        final UserModel[] storedUser = new UserModel[1];
        storedUser[0] = user;
        this.setCurrentUser(storedUser);
        this.mockCallback(user, getPosts(), mockFavourite);
        setMockUser(storedUser);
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
        this.mockCallback(fakeEmployeeUser, getPosts(), mockFavourite);
        mockUserCallback(fakeEmployeeUser);
        publicProfileActivity.getScenario().onActivity(
                activity -> activity.dependencyInjection(
                        mockAuthManager,
                        mockFavouriteController,
                        mockPostController,
                        mockDashboardController,
                        "1",
                        fakeEmployeeUser)
        );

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
        this.updateMockCallbacks(fakeEmployerUser);
        this.mockCallback(fakeEmployerUser, getPosts(), mockFavourite);
        mockUserCallback(fakeEmployerUser);
        publicProfileActivity.getScenario().onActivity(
                activity -> activity.dependencyInjection(
                        mockAuthManager,
                        mockFavouriteController,
                        mockPostController,
                        mockDashboardController,
                        "1",
                        fakeEmployerUser)
        );

        onView(withId(R.id.topBar)).check(matches(isDisplayed()));
        onView(withId(R.id.appLogo)).check(matches(isDisplayed()));
        onView(withId(R.id.bottomBar)).check(matches(isDisplayed()));
        onView(withId(R.id.homeButton)).check(matches(isDisplayed()));
        onView(withId(R.id.profileButton)).check(matches(isDisplayed()));
        onView(withId(R.id.postingsButton)).check(matches(isDisplayed()));
        onView(withId(R.id.totalIncomeContainer)).check(matches(not(isDisplayed())));
        onView(withId(R.id.accountName)).check(matches(isDisplayed()));
        onView(withId(R.id.userPicture)).check(matches(isDisplayed()));
        onView(withId(R.id.userRating)).check(matches(isDisplayed()));
        onView(withId(R.id.pastJobs)).check(matches(isDisplayed()));
        onView(withId(R.id.addFavouritesButton)).check(matches(isDisplayed()));
    }

    @Test
    public void checkAddToFavouritesButtonForEmployee() {
        this.updateMockCallbacks(fakeEmployeeUser);
        this.mockCallback(fakeEmployeeUser, getPosts(), mockFavourite);
        mockUserCallback(fakeEmployeeUser);
        publicProfileActivity.getScenario().onActivity(
                activity -> activity.dependencyInjection(
                        mockAuthManager,
                        mockFavouriteController,
                        mockPostController,
                        mockDashboardController,
                        "1",
                        fakeEmployeeUser)
        );

        onView(withId(R.id.addFavouritesButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.EMPLOYEE_ADDED_TO_FAVOURITES)));
        onView(withId(R.id.statusLabel)).check(matches(isDisplayed()));
    }

    @Test
    public void checkAddToFavouritesButtonForEmployer() {
        this.updateMockCallbacks(fakeEmployerUser);
        this.mockCallback(fakeEmployerUser, getPosts(), mockFavourite);
        mockUserCallback(fakeEmployerUser);
        publicProfileActivity.getScenario().onActivity(
                activity -> activity.dependencyInjection(
                        mockAuthManager,
                        mockFavouriteController,
                        mockPostController,
                        mockDashboardController,
                        "1",
                        fakeEmployerUser)
        );

        onView(withId(R.id.addFavouritesButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.EMPLOYER_ADDED_TO_FAVOURITES)));
        onView(withId(R.id.statusLabel)).check(matches(isDisplayed()));
    }
}