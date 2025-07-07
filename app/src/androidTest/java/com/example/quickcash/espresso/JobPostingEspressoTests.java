package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.RootMatchers.isPlatformPopup;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.allOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import android.location.Address;
import android.view.View;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash.R;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.lib.Logger;
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.activities.JobPost;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.utils.services.LocationServices;
import com.example.quickcash.utils.validation.PostValidation;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class JobPostingEspressoTests {
    @Rule
    public ActivityScenarioRule<JobPost> activity = new ActivityScenarioRule<>(JobPost.class);
    private PostController mockController;
    private LocationServices mockLocationService;

    private final String title = TestConstants.JobPost.TITLE;
    private final String description = TestConstants.JobPost.DESCRIPTION;
    private final String rateFixed = TestConstants.JobPost.RATE;
    private final String amount = TestConstants.JobPost.PAY;
    private final String day = TestConstants.JobPost.START_DAY;
    private final String month = TestConstants.JobPost.START_MONTH;
    private final String year = TestConstants.JobPost.START_YEAR;
    private final String location = TestConstants.JobPost.ADDRESS;
    private final String duration = TestConstants.JobPost.DURATION;
    private final String durationUnit = TestConstants.JobPost.DURATION_UNIT;
    private final String category = TestConstants.JobPost.JOB_TYPE;
    private final String urgency = TestConstants.JobPost.URGENCY;

    public void setReturnedAddress(List<Address> addresses) {
        doAnswer(invoke -> {
            FirebaseCallback<List<Address>> callback = invoke.getArgument(1);
            callback.onSuccess(new Response<>(true, addresses, ResponseTypes.SUCCESS));
            return null;
        }).when(mockLocationService).searchAddress(anyString(), any());
    }

    @Before
    public void setup() throws Exception {
        try {
            mockController = mock(PostController.class);
            mockLocationService = mock(LocationServices.class);

            List<Address> fakeAddresses = new ArrayList<>();

            Address fakeAddress = new Address(Locale.getDefault());
            fakeAddress.setAddressLine(0, location);

            fakeAddresses.add(fakeAddress);

            this.setReturnedAddress(fakeAddresses);

            activity.getScenario().onActivity(activity -> {
               activity.dependencyInjection(mockController, new PostValidation(), mockLocationService);
            });
        }
        catch (Exception e) {
            Logger.error(EnvironmentConstants.ESPRESSO_TAG, "Failed to instantiate mock controller. Aborting...");
            throw new Exception(String.format("Job posting espresso test aborted; mock failed. %s", e));
        }
    }

    @Test
    public void checkIfUIExists() {
        onView(withId(R.id.title)).check(matches(isDisplayed()));
        onView(withId(R.id.description)).check(matches(isDisplayed()));
        onView(withId(R.id.rate)).check(matches(isDisplayed()));
        onView(withId(R.id.day)).check(matches(isDisplayed()));
        onView(withId(R.id.month)).check(matches(isDisplayed()));
        onView(withId(R.id.year)).check(matches(isDisplayed()));
        onView(withId(R.id.location)).check(matches(isDisplayed()));
        onView(withId(R.id.duration)).check(matches(isDisplayed()));
        onView(withId(R.id.durationUnit)).check(matches(isDisplayed()));
        onView(withId(R.id.category)).check(matches(isDisplayed()));
        onView(withId(R.id.urgency)).check(matches(isDisplayed()));
        onView(withId(R.id.postButton)).check(matches(isDisplayed()));
    }

    @Test
    public void checkValidPost() {
        onView(withId(R.id.title)).perform(typeText(title), closeSoftKeyboard());
        onView(withId(R.id.description)).perform(typeText(description), closeSoftKeyboard());
        onView(withId(R.id.rate)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(rateFixed))).perform(click());
        onView(withId(R.id.amount)).perform(typeText(amount), closeSoftKeyboard());
        onView(withId(R.id.day)).perform(typeText(day), closeSoftKeyboard());
        onView(withId(R.id.month)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(month))).perform(click());
        onView(withId(R.id.year)).perform(typeText(year), closeSoftKeyboard());
        onView(withId(R.id.location)).perform(typeText(location), closeSoftKeyboard());

        final View[] decorView = new View[1];
        activity.getScenario().onActivity(activity -> {
            decorView[0] = activity.getWindow().getDecorView();
        });

        onData(allOf(is(instanceOf(String.class)), is(location)))
                .inRoot(isPlatformPopup())
                .perform(click());

        onView(withId(R.id.duration)).perform(typeText(duration), closeSoftKeyboard());
        onView(withId(R.id.durationUnit)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(durationUnit))).perform(click());
        onView(withId(R.id.category)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(category))).perform(click());
        onView(withId(R.id.urgency)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(urgency))).perform(click());
        onView(withId(R.id.postButton)).perform(click());

        verify(mockController).createNewPost(any(FirebaseCallback.class), any(PostModel.class));
    }

    @Test
    public void checkInvalidRate() {
        onView(withId(R.id.title)).perform(typeText(title), closeSoftKeyboard());
        onView(withId(R.id.description)).perform(typeText(description), closeSoftKeyboard());
        onView(withId(R.id.day)).perform(typeText(day), closeSoftKeyboard());
        onView(withId(R.id.month)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(month))).perform(click());
        onView(withId(R.id.year)).perform(typeText(year), closeSoftKeyboard());
        onView(withId(R.id.location)).perform(typeText(location), closeSoftKeyboard());

        final View[] decorView = new View[1];
        activity.getScenario().onActivity(activity -> {
            decorView[0] = activity.getWindow().getDecorView();
        });

        onData(allOf(is(instanceOf(String.class)), is(location)))
                .inRoot(isPlatformPopup())
                .perform(click());

        onView(withId(R.id.duration)).perform(typeText(duration), closeSoftKeyboard());
        onView(withId(R.id.durationUnit)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(durationUnit))).perform(click());
        onView(withId(R.id.category)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(category))).perform(click());
        onView(withId(R.id.urgency)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(urgency))).perform(click());
        onView(withId(R.id.postButton)).perform(click());

        verify(mockController, never()).createNewPost(any(FirebaseCallback.class), any(PostModel.class));
    }

    @Test
    public void checkInvalidTitle() {
        onView(withId(R.id.description)).perform(typeText(description), closeSoftKeyboard());
        onView(withId(R.id.rate)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(rateFixed))).perform(click());
        onView(withId(R.id.amount)).perform(typeText(amount), closeSoftKeyboard());
        onView(withId(R.id.day)).perform(typeText(day), closeSoftKeyboard());
        onView(withId(R.id.month)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(month))).perform(click());
        onView(withId(R.id.year)).perform(typeText(year), closeSoftKeyboard());
        onView(withId(R.id.location)).perform(typeText(location), closeSoftKeyboard());

        final View[] decorView = new View[1];
        activity.getScenario().onActivity(activity -> {
            decorView[0] = activity.getWindow().getDecorView();
        });

        onData(allOf(is(instanceOf(String.class)), is(location)))
                .inRoot(isPlatformPopup())
                .perform(click());

        onView(withId(R.id.duration)).perform(typeText(duration), closeSoftKeyboard());
        onView(withId(R.id.durationUnit)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(durationUnit))).perform(click());
        onView(withId(R.id.category)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(category))).perform(click());
        onView(withId(R.id.urgency)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(urgency))).perform(click());
        onView(withId(R.id.postButton)).perform(click());

        verify(mockController, never()).createNewPost(any(FirebaseCallback.class), any(PostModel.class));
    }

    @Test
    public void checkInvalidDate() {
        onView(withId(R.id.title)).perform(typeText(title), closeSoftKeyboard());
        onView(withId(R.id.description)).perform(typeText(description), closeSoftKeyboard());
        onView(withId(R.id.rate)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(rateFixed))).perform(click());
        onView(withId(R.id.amount)).perform(typeText(amount), closeSoftKeyboard());
        onView(withId(R.id.location)).perform(typeText(location), closeSoftKeyboard());

        final View[] decorView = new View[1];
        activity.getScenario().onActivity(activity -> {
            decorView[0] = activity.getWindow().getDecorView();
        });

        onData(allOf(is(instanceOf(String.class)), is(location)))
                .inRoot(isPlatformPopup())
                .perform(click());

        onView(withId(R.id.duration)).perform(typeText(duration), closeSoftKeyboard());
        onView(withId(R.id.durationUnit)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(durationUnit))).perform(click());
        onView(withId(R.id.category)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(category))).perform(click());
        onView(withId(R.id.urgency)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(urgency))).perform(click());
        onView(withId(R.id.postButton)).perform(click());

        verify(mockController, never()).createNewPost(any(FirebaseCallback.class), any(PostModel.class));
    }

    @Test
    public void checkInvalidDuration() {
        onView(withId(R.id.title)).perform(typeText(title), closeSoftKeyboard());
        onView(withId(R.id.description)).perform(typeText(description), closeSoftKeyboard());
        onView(withId(R.id.rate)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(rateFixed))).perform(click());
        onView(withId(R.id.day)).perform(typeText(day), closeSoftKeyboard());
        onView(withId(R.id.month)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(month))).perform(click());
        onView(withId(R.id.year)).perform(typeText(year), closeSoftKeyboard());
        onView(withId(R.id.amount)).perform(typeText(amount), closeSoftKeyboard());
        onView(withId(R.id.location)).perform(typeText(location), closeSoftKeyboard());

        final View[] decorView = new View[1];
        activity.getScenario().onActivity(activity -> {
            decorView[0] = activity.getWindow().getDecorView();
        });

        onData(allOf(is(instanceOf(String.class)), is(location)))
                .inRoot(isPlatformPopup())
                .perform(click());

        onView(withId(R.id.category)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(category))).perform(click());
        onView(withId(R.id.urgency)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(urgency))).perform(click());
        onView(withId(R.id.postButton)).perform(click());

        verify(mockController, never()).createNewPost(any(FirebaseCallback.class), any(PostModel.class));
    }

    @Test
    public void checkInvalidCategory() {
        onView(withId(R.id.title)).perform(typeText(title), closeSoftKeyboard());
        onView(withId(R.id.description)).perform(typeText(description), closeSoftKeyboard());
        onView(withId(R.id.rate)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(rateFixed))).perform(click());
        onView(withId(R.id.amount)).perform(typeText(amount), closeSoftKeyboard());
        onView(withId(R.id.day)).perform(typeText(day), closeSoftKeyboard());
        onView(withId(R.id.month)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(month))).perform(click());
        onView(withId(R.id.year)).perform(typeText(year), closeSoftKeyboard());
        onView(withId(R.id.location)).perform(typeText(location), closeSoftKeyboard());

        final View[] decorView = new View[1];
        activity.getScenario().onActivity(activity -> {
            decorView[0] = activity.getWindow().getDecorView();
        });

        onData(allOf(is(instanceOf(String.class)), is(location)))
                .inRoot(isPlatformPopup())
                .perform(click());

        onView(withId(R.id.duration)).perform(typeText(duration), closeSoftKeyboard());
        onView(withId(R.id.durationUnit)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(durationUnit))).perform(click());
        onView(withId(R.id.urgency)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(urgency))).perform(click());
        onView(withId(R.id.postButton)).perform(click());

        verify(mockController, never()).createNewPost(any(FirebaseCallback.class), any(PostModel.class));
    }

    @Test
    public void checkInvalidUrgency() {
        onView(withId(R.id.title)).perform(typeText(title), closeSoftKeyboard());
        onView(withId(R.id.description)).perform(typeText(description), closeSoftKeyboard());
        onView(withId(R.id.rate)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(rateFixed))).perform(click());
        onView(withId(R.id.amount)).perform(typeText(amount), closeSoftKeyboard());
        onView(withId(R.id.day)).perform(typeText(day), closeSoftKeyboard());
        onView(withId(R.id.month)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(month))).perform(click());
        onView(withId(R.id.year)).perform(typeText(year), closeSoftKeyboard());
        onView(withId(R.id.location)).perform(typeText(location), closeSoftKeyboard());

        final View[] decorView = new View[1];
        activity.getScenario().onActivity(activity -> {
            decorView[0] = activity.getWindow().getDecorView();
        });

        onData(allOf(is(instanceOf(String.class)), is(location)))
                .inRoot(isPlatformPopup())
                .perform(click());

        onView(withId(R.id.duration)).perform(typeText(duration), closeSoftKeyboard());
        onView(withId(R.id.durationUnit)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(durationUnit))).perform(click());
        onView(withId(R.id.category)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(category))).perform(click());
        onView(withId(R.id.postButton)).perform(click());

        verify(mockController, never()).createNewPost(any(FirebaseCallback.class), any(PostModel.class));
    }
}
