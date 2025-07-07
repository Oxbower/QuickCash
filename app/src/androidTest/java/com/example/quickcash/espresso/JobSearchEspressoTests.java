package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.pressKey;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash.R;
import com.example.quickcash.activities.JobSearch;
import com.example.quickcash.activities.Login;

import org.junit.Rule;
import org.junit.Test;

public class JobSearchEspressoTests {
    @Rule
    public ActivityScenarioRule<JobSearch> activity = new ActivityScenarioRule<>(JobSearch.class);

    @Test
    public void checkIfUIExists() {
        onView(withId(R.id.searchBar)).check(matches(isDisplayed()));
        onView(withId(R.id.searchButton)).check(matches(isDisplayed()));
        onView(withId(R.id.filterMenu)).check(matches(isDisplayed()));
        onView(withId(R.id.resultsRecyclerView)).check(matches(isDisplayed()));
        onView(withId(R.id.topBar)).check(matches(isDisplayed()));
        onView(withId(R.id.appLogo)).check(matches(isDisplayed()));
        onView(withId(R.id.bottomBar)).check(matches(isDisplayed()));
        onView(withId(R.id.homeButton)).check(matches(isDisplayed()));
        onView(withId(R.id.profileButton)).check(matches(isDisplayed()));
        onView(withId(R.id.postingsButton)).check(matches(isDisplayed()));
    }

    @Test
    public void checkIfHamburgerUIExists() {
        onView(withId(R.id.filterMenu)).perform(click());
        onView(withId(R.id.favEmployersButton)).check(matches(isDisplayed()));
        onView(withId(R.id.favJobTypesButton)).check(matches(isDisplayed()));
        onView(withId(R.id.jobTypeFilter)).check(matches(isDisplayed()));
        onView(withId(R.id.maxPayTitle)).check(matches(isDisplayed()));
        onView(withId(R.id.maxPayTitle)).check(matches(isDisplayed()));
        onView(withId(R.id.minPay)).check(matches(isDisplayed()));
        onView(withId(R.id.maxPay)).check(matches(isDisplayed()));
        onView(withId(R.id.durationUnits)).check(matches(isDisplayed()));
        onView(withId(R.id.minDuration)).check(matches(isDisplayed()));
        onView(withId(R.id.maxDuration)).check(matches(isDisplayed()));
    }

}
