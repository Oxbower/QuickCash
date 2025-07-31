package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.mockito.Mockito.mock;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash.R;
import com.example.quickcash.activities.Notifications;
import com.example.quickcash.controllers.NotificationsController;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class NotificationEspressoTests {
    @Rule
    public ActivityScenarioRule<Notifications> activity = new ActivityScenarioRule<>(Notifications.class);

    private NotificationsController mockController;

    @Before
    public void setup() {
        mockController = mock(NotificationsController.class);
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockController));
    }

    @Test
    public void checkUIExistsForEmployeeNotificationPage() {
        onView(withId(R.id.topBar)).check(matches(isDisplayed()));
        onView(withId(R.id.appLogo)).check(matches(isDisplayed()));
        onView(withId(R.id.notificationButton)).check(matches(isDisplayed()));
        onView(withId(R.id.bottomBar)).check(matches(isDisplayed()));
        onView(withId(R.id.homeButton)).check(matches(isDisplayed()));
        onView(withId(R.id.profileButton)).check(matches(isDisplayed()));
        onView(withId(R.id.notificationsHeading)).check(matches(isDisplayed()));
    }
}
