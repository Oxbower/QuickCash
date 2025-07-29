package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.util.Log;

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

import java.util.List;

public class PublicProfileEspressoTests {
    @Rule
    public ActivityScenarioRule<PublicProfile> publicProfileActivity = new ActivityScenarioRule<PublicProfile>(PublicProfile.class);



    private DashboardController mockDashboardController;
    private AuthManager mockAuthManager;
    private UserController userControllerMock;
    private PostController mockPostController;
    public UserModel fakeEmployeeUser;
    public UserModel fakeEmployerUser;
    public DashboardValidation dashboardValidation;

    private void mockCallback(UserModel user) {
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
    }

    private void setCurrentUser(UserModel[] storedUser) {
        doAnswer(invoke -> {
            storedUser[0] = invoke.getArgument(0);
            return null;
        }).when(mockDashboardController).setCurrentUser(any(UserModel.class));

        when(mockDashboardController.getUserName()).thenAnswer(invoke -> storedUser[0].name);
        when(mockDashboardController.getUserRole()).thenAnswer(invoke -> storedUser[0].role);
        when(mockDashboardController.getCurrentUser()).thenAnswer(invoke -> storedUser[0]);
    }

    @Before
    public void setup() throws Exception {
        try {
            dashboardValidation = new DashboardValidation();

            mockDashboardController = mock(DashboardController.class);
            mockPostController = mock(PostController.class);

            mockAuthManager = mock(AuthManager.class);
            when(mockAuthManager.getUID()).thenReturn(TestConstants.ValidUser.UID);

            fakeEmployeeUser = new UserModel();
            fakeEmployerUser = new UserModel();

            fakeEmployeeUser.setUserModel(
                    TestConstants.ValidUser.EMAIL,
                    TestConstants.ValidUser.PASSWORD,
                    TestConstants.ValidUser.NAME,
                    TestConstants.ValidUser.PHONE_NUMBER,
                    TestConstants.ValidUser.ROLE_EMPLOYEE);
            fakeEmployerUser.setUserModel(
                    TestConstants.ValidUser.EMAIL,
                    TestConstants.ValidUser.PASSWORD,
                    TestConstants.ValidUser.NAME,
                    TestConstants.ValidUser.PHONE_NUMBER,
                    TestConstants.ValidUser.ROLE_EMPLOYER);

            fakeEmployerUser.setAuthManager(mockAuthManager);
            fakeEmployeeUser.setAuthManager(mockAuthManager);

            final UserModel[] storedUser = new UserModel[1];
            this.setCurrentUser(storedUser);
            this.mockCallback(fakeEmployeeUser);

            publicProfileActivity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockPostController, mockDashboardController));
        } catch (Exception e) {
            Log.e(EnvironmentConstants.ESPRESSO_TAG, "Failed to instantiate dashboard mock controller. Aborting...");
            throw new Exception(String.format("Dashboard espresso test aborted; mock failed, %s.", e));
        }
    }

    @Test
    public void checkUIExistsForEmployeePublicProfile() {
        this.mockCallback(fakeEmployeeUser);
        publicProfileActivity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockPostController, mockDashboardController));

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
        this.mockCallback(fakeEmployerUser);
        publicProfileActivity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockPostController, mockDashboardController));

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
        this.mockCallback(fakeEmployeeUser);
        publicProfileActivity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockPostController, mockDashboardController));

        onView(withId(R.id.addFavouritesButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.EMPLOYEE_ADDED_TO_FAVOURITES)));
        onView(withId(R.id.statusLabel)).check(matches(isDisplayed()));
    }

    @Test
    public void checkAddToFavouritesButtonForEmployer() {
        this.mockCallback(fakeEmployerUser);
        publicProfileActivity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockPostController, mockDashboardController));

        onView(withId(R.id.addFavouritesButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.EMPLOYER_ADDED_TO_FAVOURITES)));
        onView(withId(R.id.statusLabel)).check(matches(isDisplayed()));
    }
}
