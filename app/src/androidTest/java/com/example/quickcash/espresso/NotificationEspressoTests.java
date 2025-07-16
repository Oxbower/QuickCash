package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash.R;
import com.example.quickcash.activities.Dashboard;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.firebase.AuthManager;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class NotificationEspressoTests {
    @Rule
    public ActivityScenarioRule<Dashboard> activity = new ActivityScenarioRule<Dashboard>(Dashboard.class);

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

        activity.getScenario().onActivity(activity -> activity.dependencyInjection(authManagerMock, userControllerMock, mockEmployee));
    }

    @Test
    public void checkNotificationBellIconExists() {
        onView(withId(R.id.bellIcon)).check(matches(isDisplayed()));
    }

    @Test
    public void checkNotificationBellIconRedirection() {
        onView(withId(R.id.bellIcon)).perform(click());
        onView(withId(R.id.notificationTitle)).check(matches(isDisplayed()));
    }

    @Test
    public void checkUIExistsForEmployeeNotificationPage() {
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(authManagerMock, userControllerMock, mockEmployee));
        onView(withId(R.id.bellIcon)).perform(click());
        onView(withId(R.id.logo)).check(matches(isDisplayed()));
        onView(withId(R.id.notificationTitle)).check(matches(isDisplayed()));
        onView(withId(R.id.matchedJobsTitle)).check(matches(isDisplayed()));
    }

    @Test
    public void checkUIExistsForEmployerNotificationPage() {
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(authManagerMock, userControllerMock, mockEmployer));
        onView(withId(R.id.bellIcon)).perform(click());
        onView(withId(R.id.logo)).check(matches(isDisplayed()));
        onView(withId(R.id.notificationTitle)).check(matches(isDisplayed()));
        onView(withId(R.id.matchedEmployeesTitle)).check(matches(isDisplayed()));
    }

    @Test
    public void checkJobPostCardRedirection() {
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(authManagerMock, userControllerMock, mockEmployee));
        onView(withId(R.id.bellIcon)).perform(click());
        onView(withId(R.id.jobPostCard)).perform(click());
        onView(withId(R.id.jobTitle)).check(matches(isDisplayed()));
    }

    @Test
    public void checkProfileIconRedirection() {
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(authManagerMock, userControllerMock, mockEmployer));
        onView(withId(R.id.bellIcon)).perform(click());
        onView(withId(R.id.profileIcon)).perform(click());
        onView(withId(R.id.accountName)).check(matches(isDisplayed()));
    }
}
