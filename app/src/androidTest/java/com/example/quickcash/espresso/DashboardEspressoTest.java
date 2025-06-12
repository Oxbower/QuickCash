package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.mockito.Mockito.mock;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash.R;
import com.example.quickcash.controllers.DashboardController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.firebase.UserAccount;

import org.junit.Test;

public class DashboardEspressoTest {
    public ActivityScenarioRule<com.example.quickcash.activities.Dashboard> activity =
            new ActivityScenarioRule<>(com.example.quickcash.activities.Dashboard.class);

    public DashboardController mockController;

    public UserAccount fakeAccount;
    public UserModel fakeEmployeeUser;
    public UserModel fakeEmployerUser;


    @Test
    public void setup() throws Exception {
        //TODO: need to add a force activity switch on main to land
        //  on dashboard without having to perform login
        mockController = mock(DashboardController.class);

        //TODO: convert to mocks after I have a clearer idea of how we are handling injections
        fakeAccount = new UserAccount();
        fakeEmployeeUser = new UserModel();

        fakeEmployeeUser.setUserModel(fakeAccount, "test@email.com", "Employee User", "1234567890", "Employee");
        fakeEmployerUser.setUserModel(fakeAccount, "test@email.com", "Employer User", "1234567890", "Employer");

        activity.getScenario().onActivity(activity -> {
           activity.dependencyInjection(fakeAccount, fakeEmployeeUser, mockController);
        });
    }

    @Test
    public void checkToolBarExists () {
        //TODO: Rename and fix as necessary, should exist for both variants

        //top tool bar
        onView(withId(R.id.topBar)).check(matches(isDisplayed()));
        onView(withId(R.id.appLogo)).check(matches(isDisplayed()));
        onView(withId(R.id.logoutButton)).check(matches(isDisplayed()));

        //bottom tool bar
        onView(withId(R.id.bottomBar)).check(matches(isDisplayed()));
        onView(withId(R.id.homeButton)).check(matches(isDisplayed()));
        onView(withId(R.id.userButton)).check(matches(isDisplayed()));
        onView(withId(R.id.searchButton)).check(matches(isDisplayed()));
    }

    @Test
    public void checkCommonFragments () {
        onView(withId(R.id.welcomeMessage)).check(matches(isDisplayed()));
        onView(withId(R.id.userName)).check(matches(isDisplayed()));
        onView(withId(R.id.userPicture)).check(matches(isDisplayed()));
    }

    @Test
    public void checkWelcomeMessage () {
        onView(withId(R.id.welcomeMessage)).check(matches(withText("Welcome")));
        onView(withId(R.id.userName)).check(matches(withText("Test User")));
    }

    @Test
    public void checkEmployeeDashboard () {
        activity.getScenario().onActivity(activity -> {
            activity.dependencyInjection(fakeAccount, fakeEmployeeUser, mockController);
        });

        onView(withId(R.id.currentJobs)).check(matches(isDisplayed()));
        onView(withId(R.id.completedJobs)).check(matches(isDisplayed()));
    }

    @Test
    public void checkEmployerDashboard () {
        activity.getScenario().onActivity(activity -> {
            activity.dependencyInjection(fakeAccount, fakeEmployerUser, mockController);
        });

        onView(withId(R.id.currentJobs)).check(matches(isDisplayed()));
        onView(withId(R.id.activeJobs)).check(matches(isDisplayed()));
        onView(withId(R.id.comepletedJobs)).check(matches(isDisplayed()));
    }
}
