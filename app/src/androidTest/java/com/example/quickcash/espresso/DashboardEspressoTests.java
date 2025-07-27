package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.CoreMatchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.util.Log;

import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.quickcash.R;
import com.example.quickcash.activities.Dashboard;
import com.example.quickcash.controllers.DashboardController;
import com.example.quickcash.controllers.PostController;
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

public class DashboardEspressoTests {
    @Rule
    public ActivityScenarioRule<Dashboard> activity = new ActivityScenarioRule<>(Dashboard.class);

    private DashboardController mockDashboardController;
    private AuthManager mockAuthManager;
    private PostController mockPostController;

    public UserModel fakeEmployeeUser;
    public UserModel fakeEmployerUser;
    public DashboardValidation dashboardValidation;
    public String welcomeMessage;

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

    private void instantiateStrings() {
        welcomeMessage = InstrumentationRegistry.getInstrumentation().getTargetContext().getString(R.string.welcome_message);
    }

    @Before
    public void setup() throws Exception {
        try {
            this.instantiateStrings();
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

            activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockPostController, mockDashboardController));
        } catch (Exception e) {
            Log.e(EnvironmentConstants.ESPRESSO_TAG, "Failed to instantiate dashboard mock controller. Aborting...");
            throw new Exception(String.format("Dashboard espresso test aborted; mock failed, %s.", e));
        }
    }

    @Test
    public void checkIfDashboardUIExists() {
        onView(withId(R.id.topBar)).check(matches(isDisplayed()));
        onView(withId(R.id.appLogo)).check(matches(isDisplayed()));
        onView(withId(R.id.bottomBar)).check(matches(isDisplayed()));
        onView(withId(R.id.homeButton)).check(matches(isDisplayed()));
        onView(withId(R.id.profileButton)).check(matches(isDisplayed()));
        onView(withId(R.id.postingsButton)).check(matches(isDisplayed()));
        onView(withId(R.id.welcomeMessage)).check(matches(isDisplayed()));
        onView(withId(R.id.accountName)).check(matches(isDisplayed()));
        onView(withId(R.id.userPicture)).check(matches(isDisplayed()));
        onView(withId(R.id.userRating)).check(matches(isDisplayed()));
    }

    @Test
    public void checkWelcomeMessage() {
        onView(withId(R.id.welcomeMessage)).check(matches(withText(welcomeMessage)));
        onView(withId(R.id.accountName)).check(matches(withText(fakeEmployeeUser.name)));
    }

    @Test
    public void checkEmployeeDashboard() {
        this.mockCallback(fakeEmployeeUser);
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockPostController, mockDashboardController));
        onView(withId(R.id.activeJobs)).check(matches(isDisplayed()));
        onView(withId(R.id.completedJobs)).check(matches(isDisplayed()));
    }

    @Test
    public void checkEmployerDashboard() {
        this.mockCallback(fakeEmployerUser);
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockPostController, mockDashboardController));
        onView(withId(R.id.activePosts)).check(matches(isDisplayed()));
        onView(withId(R.id.activeJobs)).check(matches(isDisplayed()));
        onView(withId(R.id.completedJobs)).check(matches(isDisplayed()));
    }

    @Test
    public void checkEmployeeDashboardShowIncome() {
        this.mockCallback(fakeEmployeeUser);
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockPostController, mockDashboardController));
        onView(withId(R.id.incomeAmount)).check(matches(isDisplayed()));
    }

    @Test
    public void checkEmployerDashboardNotShowIncome() {
        this.mockCallback(fakeEmployerUser);
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockPostController, mockDashboardController));
        onView(withId(R.id.incomeAmount)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
    }

    @Test
    public void checkNoPayPalRedirect() {
        onView(withId(R.id.postingsButton)).perform(click());
        onView(withId(R.id.accountDetailsTitle)).check(matches(isDisplayed()));
    }

    @Test
    public void checkWithPayPalRedirect() {
        onView(withId(R.id.profileButton)).perform(click());
        onView(withId(R.id.addPayPalButton)).perform(click());
        onView(withId(R.id.postingsButton)).perform(click());
        onView(withId(R.id.accountDetailsTitle)).check(matches(not(isDisplayed())));
    }
}
