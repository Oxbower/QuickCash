package com.example.quickcash.espresso;
import com.example.quickcash.utils.firebase.UserAccount;
import com.google.firebase.auth.FirebaseAuth;

import com.example.quickcash.activities.Dashboard;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.pressBack;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import com.example.quickcash.R;


import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import org.junit.Rule;
import org.junit.Test;
public class DashboardTests {
    @Rule
    public ActivityScenarioRule<Dashboard> activityActivityScenarioRule = new ActivityScenarioRule<>(Dashboard.class);

    @Test
    public void logoutButtonAppearsOnScreen() {
        Espresso.onView(withId(R.id.logoutBtn)).check(matches(isDisplayed()));
    }

    @Test
    public void logoutButtonRedirectUserToLogin() {
        Espresso.onView(withId(R.id.logoutBtn)).perform(click());
        Espresso.onView(withId(R.id.loginEmail)).check(matches(isDisplayed()));
    }

    @Test
    public void userCannotReturnDashboardAfterLogout() {
        Espresso.onView(withId(R.id.logoutBtn)).perform(click());
        pressBack();
        Espresso.onView(withId(R.id.loginEmail)).check(matches(isDisplayed()));
    }

    @Test
    public void userIsLoggedOutFromFirebase() {
        UserAccount userAccount = new UserAccount();
        userAccount.logoutAccount();
        assertNull(FirebaseAuth.getInstance().getCurrentUser());
    }
}
