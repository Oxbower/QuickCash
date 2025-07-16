package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash.R;
import com.example.quickcash.activities.Dashboard;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.firebase.AuthManager;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class PublicProfileEspressoTests {
    @Rule
    public ActivityScenarioRule<PublicProfile> publicProfileActivity = new ActivityScenarioRule<PublicProfile>(PublicProfile.class);
    @Rule
    public ActivityScenarioRule<Dashboard> dashboardActivity = new ActivityScenarioRule<Dashboard>(Dashboard.class);


    private AuthManager authManagerMock;
    private UserController userControllerMock;
    public UserModel mockEmployee;
    public UserModel mockEmployer;

    @Before
    public void setup() {
        authManagerMock = mock(AuthManager.class);
        userControllerMock = mock(UserController.class);

        when(authManagerMock.getUID()).thenReturn(TestConstants.ValidUser.UID);

        mockEmployee = new UserModel();
        mockEmployer = new UserModel();

        mockEmployee.setUserModel(TestConstants.ValidUser.EMAIL,
                TestConstants.ValidUser.PASSWORD,
                TestConstants.ValidUser.NAME,
                TestConstants.ValidUser.PHONE_NUMBER,
                TestConstants.ValidUser.ROLE_EMPLOYEE);
        mockEmployer.setUserModel(TestConstants.ValidUser.EMAIL,
                TestConstants.ValidUser.PASSWORD,
                TestConstants.ValidUser.NAME,
                TestConstants.ValidUser.PHONE_NUMBER,
                TestConstants.ValidUser.ROLE_EMPLOYER);

        mockEmployee.setAuthManager(authManagerMock);
        mockEmployer.setAuthManager(authManagerMock);

        publicProfileActivity.getScenario().onActivity(activity -> activity.dependencyInjection(authManagerMock, userControllerMock, mockEmployee));
    }

    @Test
    public void checkUIExistsForEmployeePublicProfile() {
        publicProfileActivity.getScenario().onActivity(activity -> activity.dependencyInjection(authManagerMock, userControllerMock, mockEmployee));

        onView(withId(R.id.logo)).check(matches(isDisplayed()));
        onView(withId(R.id.accountName)).check(matches(isDisplayed()));
        onView(withId(R.id.accountRating)).check(matches(isDisplayed()));
        onView(withId(R.id.totalIncome)).check(matches(isDisplayed()));
        onView(withId(R.id.jobHistoryTitle)).check(matches(isDisplayed()));
        onView(withId(R.id.addFavouritesButton)).check(matches(isDisplayed()));
    }

    @Test
    public void checkUIExistsForEmployerPublicProfile() {
        publicProfileActivity.getScenario().onActivity(activity -> activity.dependencyInjection(authManagerMock, userControllerMock, mockEmployer));

        onView(withId(R.id.logo)).check(matches(isDisplayed()));
        onView(withId(R.id.accountName)).check(matches(isDisplayed()));
        onView(withId(R.id.accountRating)).check(matches(isDisplayed()));
        onView(withId(R.id.previousPostingsTitle)).check(matches(isDisplayed()));
        onView(withId(R.id.addFavouritesButton)).check(matches(isDisplayed()));
    }

    @Test
    public void checkAddToFavouritesButtonForEmployee() {
        publicProfileActivity.getScenario().onActivity(activity -> activity.dependencyInjection(authManagerMock, userControllerMock, mockEmployee));

        onView(withId(R.id.addFavouritesButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.EMPLOYEE_ADDED_TO_FAVOURITES)));
        onView(withId(R.id.statusLabel)).check(matches(isDisplayed()));
    }

    @Test
    public void checkAddToFavouritesButtonForEmployer() {
        publicProfileActivity.getScenario().onActivity(activity -> activity.dependencyInjection(authManagerMock, userControllerMock, mockEmployer));

        onView(withId(R.id.addFavouritesButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.EMPLOYER_ADDED_TO_FAVOURITES)));
        onView(withId(R.id.statusLabel)).check(matches(isDisplayed()));
    }

    @Test
    public void checkProfileIconRedirectionToEmployeePage() {
        dashboardActivity.getScenario().onActivity(activity -> activity.dependencyInjection(authManagerMock, userControllerMock, mockEmployee));

        onView(withId(R.id.profileIcon)).perform(click());
        onView(withId(R.id.jobHistoryTitle)).check(matches(isDisplayed()));
    }

    @Test
    public void checkProfileIconRedirectionToEmployerPage() {
        dashboardActivity.getScenario().onActivity(activity -> activity.dependencyInjection(authManagerMock, userControllerMock, mockEmployer));

        onView(withId(R.id.profileIcon)).perform(click());
        onView(withId(R.id.previousPostingsTitle)).check(matches(isDisplayed()));
    }
}
