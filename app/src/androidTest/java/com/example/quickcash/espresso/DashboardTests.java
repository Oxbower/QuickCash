package com.example.quickcash.espresso;
import com.example.quickcash.controllers.UserController;

import com.example.quickcash.activities.Dashboard;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.example.quickcash.R;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class DashboardTests {
    @Rule
    public ActivityScenarioRule<Dashboard> activity = new ActivityScenarioRule<>(Dashboard.class);
    private UserController mockController;

    @Before
    public void setup () throws Exception {
        mockController = mock(UserController.class);

        activity.getScenario().onActivity(activity -> {
           activity.dependencyInjection(mockController);
        });
    }

    @Test
    public void logoutAppearsOnScreen() {
        onView(withId(R.id.logoutBtn)).check(matches(isDisplayed()));
    }

    @Test
    public void logoutRedirectUserToLogin() {
        onView(withId(R.id.logoutBtn)).perform(click());
        verify(mockController).logout(); //verify logout was pinged
        onView(withId(R.id.loginEmail)).check(matches(isDisplayed()));
    }

    @Test
    public void unauthorizedAfterLogout() {
        onView(withId(R.id.logoutBtn)).perform(click());
        verify(mockController).logout(); //verify logout was pinged

        assertFalse(validator.isLoggedIn(this.authManager));
    }
}
