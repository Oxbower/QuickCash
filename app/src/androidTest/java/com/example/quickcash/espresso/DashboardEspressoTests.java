package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.util.Log;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.quickcash.R;
import com.example.quickcash.activities.Dashboard;
import com.example.quickcash.controllers.DashboardController;
import com.example.quickcash.controllers.UserController;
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

public class DashboardEspressoTests {
    @Rule
    public ActivityScenarioRule<Dashboard> activity = new ActivityScenarioRule<>(Dashboard.class);

    private DashboardController mockDashboardController;
    private UserController mockUserController;
    private AuthManager mockAuthManager;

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
            mockUserController = mock(UserController.class);

            mockAuthManager = mock(AuthManager.class);
            when(mockAuthManager.getUID()).thenReturn("123456789");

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

            activity.getScenario().onActivity(activity -> {
                activity.dependencyInjection(mockAuthManager, mockDashboardController, mockUserController);
            });
        } catch (Exception e) {
            Log.e(EnvironmentConstants.ESPRESSO_TAG, "Failed to instantiate dashboard mock controller. Aborting...");
            throw new Exception(String.format("Dashboard espresso test aborted; mock failed, %s.", e));
        }
    }

    @Test
    public void checkToolBarExists() {
        onView(withId(R.id.topBar)).check(matches(isDisplayed()));
        onView(withId(R.id.appLogo)).check(matches(isDisplayed()));
        onView(withId(R.id.logoutButton)).check(matches(isDisplayed()));
        onView(withId(R.id.bottomBar)).check(matches(isDisplayed()));
        onView(withId(R.id.homeButton)).check(matches(isDisplayed()));
        onView(withId(R.id.profileButton)).check(matches(isDisplayed()));
        onView(withId(R.id.postingsButton)).check(matches(isDisplayed()));
    }

    @Test
    public void checkCommonFragments() {
        onView(withId(R.id.welcomeMessage)).check(matches(isDisplayed()));
        onView(withId(R.id.userName)).check(matches(isDisplayed()));
        onView(withId(R.id.userPicture)).check(matches(isDisplayed()));
    }

    @Test
    public void checkWelcomeMessage() {
        onView(withId(R.id.welcomeMessage)).check(matches(withText(welcomeMessage)));
        onView(withId(R.id.userName)).check(matches(withText(TestConstants.ValidUser.NAME)));
    }

    @Test
    public void checkEmployeeDashboard() {
        this.mockCallback(fakeEmployeeUser);

        activity.getScenario().onActivity(activity -> {
            activity.dependencyInjection(mockAuthManager, mockDashboardController, mockUserController);
        });

        onView(withId(R.id.activeJobs)).check(matches(isDisplayed()));
        onView(withId(R.id.completedJobs)).check(matches(isDisplayed()));
    }

    @Test
    public void checkEmployerDashboard() {
        this.mockCallback(fakeEmployerUser);

        activity.getScenario().onActivity(activity -> {
            activity.dependencyInjection(mockAuthManager, mockDashboardController, mockUserController);
        });

        onView(withId(R.id.activePosts)).check(matches(isDisplayed()));
        onView(withId(R.id.activeJobs)).check(matches(isDisplayed()));
        onView(withId(R.id.completedJobs)).check(matches(isDisplayed()));
    }

    @Test
    public void logoutAppearsOnScreen() {
        onView(withId(R.id.logoutButton)).check(matches(isDisplayed()));
    }

    @Test
    public void logoutRedirectUserToLogin() {
        onView(withId(R.id.logoutButton)).perform(click());
        verify(mockUserController).logout();
        onView(withId(R.id.loginEmail)).check(matches(isDisplayed()));
    }

    @Test
    public void unauthorizedAfterLogout() {
        onView(withId(R.id.logoutButton)).perform(click());
        verify(mockUserController).logout();
        when(mockAuthManager.isUserLoggedIn()).thenReturn(false);
        assertFalse(dashboardValidation.isLoggedIn(this.mockAuthManager));
    }

//    @Test
//    public void accountPageInfo() {
//        onView(withId(R.id.profileButton)).perform(click());
//        onView(withId(R.id.userName)).check(matches(isDisplayed()));
//        onView(withId(R.id.userEmail)).check(matches(isDisplayed()));
//    }
//
//    @Test
//    public void accountInfoUpdate() {
//        onView(withId(R.id.profileButton)).perform(click());
//
//        onView(withId(R.id.editButton)).perform(click());
//        onView(withId(R.id.nameField)).check(matches(isDisplayed()));
//        onView(withId(R.id.emailField)).check(matches(isDisplayed()));
//
//        onView(withId(R.id.nameField)).perform(replaceText("Updated name"));
//        onView(withId(R.id.emailField)).perform(replaceText("updated@email.com"));
//
//        onView(withId(R.id.userPicture)).perform(click());
//        onView(withText("Profile picture updated")).check(matches(isDisplayed()));
//
//        onView(withId(R.id.editButton)).perform(click());
//        onView(withText("Changes saved")).check(matches(isDisplayed()));
//    }
//
//    @Test
//    public void logoutViaAccountPage() {
//        onView(withId(R.id.profileButton)).perform(click());
//        onView(withId(R.id.logoutButton)).check(matches(isDisplayed()));
//    }
//
//    @Test
//    public void addPaypalAccount() {
//        onView(withId(R.id.profileButton)).perform(click());
//        onView(withId(R.id.addPayPalButton)).check(matches(isDisplayed()));
//    }
//
//    @Test
//    public void employeeFavoritesDisplayed() {
//        this.mockCallback(fakeEmployeeUser);
//        activity.getScenario().onActivity(activity -> {
//            activity.dependencyInjection(mockAuthManager, mockDashboardController, mockUserController);
//        });
//
//        onView(withId(R.id.profileButton)).perform(click());
//        onView(withId(R.id.favoriteJobTypes)).check(matches(isDisplayed()));
//        onView(withId(R.id.favoriteEmployers)).check(matches(isDisplayed()));
//    }
//
//    @Test
//    public void employerFavoritesDisplayed() {
//        this.mockCallback(fakeEmployerUser);
//        activity.getScenario().onActivity(activity -> {
//            activity.dependencyInjection(mockAuthManager, mockDashboardController, mockUserController);
//        });
//
//        onView(withId(R.id.profileButton)).perform(click());
//        onView(withId(R.id.favoriteEmployees)).check(matches(isDisplayed()));
//    }

    @Test
    public void totalIncomeDisplayedForEmployee() {
        this.mockCallback(fakeEmployeeUser);
        activity.getScenario().onActivity(activity -> {
            activity.dependencyInjection(mockAuthManager, mockDashboardController, mockUserController);
        });
        onView(withId(R.id.TotalIncome)).check(matches(isDisplayed()));
    }

    @Test
    public void totalIncomeShowsCorrectValue() {
        this.mockCallback(fakeEmployeeUser);

        when(mockDashboardController.getTotalIncome()).thenReturn(1234.56);

        activity.getScenario().onActivity(activity -> {
            activity.dependencyInjection(mockAuthManager, mockDashboardController, mockUserController);
        });

        onView(withId(R.id.TotalIncome)).check(matches(withText("Total income: $1234.56")));
    }

    @Test
    public void totalIncomeNotDisplayedForEmployer() {
        this.mockCallback(fakeEmployerUser);
        activity.getScenario().onActivity(activity -> {
            activity.dependencyInjection(mockAuthManager, mockDashboardController, mockUserController);
        });

        onView(withId(R.id.TotalIncome)).check(matches(withText("Total income: ")));
    }

    @Test
    public void totalIncomeUpdatesWhenUserDataLoads() {

        this.mockCallback(fakeEmployeeUser);

        when(mockDashboardController.getTotalIncome()).thenReturn(999.99);

        activity.getScenario().onActivity(activity -> {
            activity.dependencyInjection(mockAuthManager, mockDashboardController, mockUserController);
        });

        onView(withId(R.id.TotalIncome)).check(matches(withText("Total income: $999.99")));
    }

    @Test
    public void totalIncomeHandlesZeroValue() {

        this.mockCallback(fakeEmployeeUser);

        when(mockDashboardController.getTotalIncome()).thenReturn(0.0);

        activity.getScenario().onActivity(activity -> {
            activity.dependencyInjection(mockAuthManager, mockDashboardController, mockUserController);
        });

        onView(withId(R.id.TotalIncome)).check(matches(withText("Total income: $0.00")));
    }

}
