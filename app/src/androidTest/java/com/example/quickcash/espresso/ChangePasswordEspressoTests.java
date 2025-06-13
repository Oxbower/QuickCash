package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import android.util.Log;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash.R;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.EnvironmentConstants;
import com.example.quickcash.utils.constants.TestConstants;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class ChangePasswordEspressoTests {
    @Rule
    public ActivityScenarioRule<ChangePassword> activity = new ActivityScenarioRule<>(ChangePassword.class);

    UserController mockController;
    FirebaseCallback<Object> mockResponse;

    private final String password = TestConstants.ValidUser.PASSWORD;

    @Before
    public void setup() throws Exception {
        try {
            mockController = mock(UserController.class);
            mockResponse = new FirebaseCallback<Object>() {
                @Override
                public void onSuccess(Object data) {}

                @Override
                public void onError(Exception e) {}
            };

            mockController.setCallback(mockResponse);
            activity.getScenario().onActivity(activity -> {
                activity.dependencyInjection(mockController);
            });
        } catch (Exception e) {
            Log.e(EnvironmentConstants.ESPRESSO_TAG, "Failed to instantiate login mock controller. Aborting...");
            throw new Exception(String.format("Login espresso test aborted; mock failed, %s.", e));
        }
    }

    @Test
    public void checkIfChangePasswordUIExists() {
        onView(withId(R.id.userPassword)).check(matches(isDisplayed()));
        onView(withId(R.id.submitButton)).check(matches(isDisplayed()));
    }

    @Test
    public void checkValidPassword() {
        onView(withId(R.id.userPassword)).perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.submitButton)).perform(click());

        verify(mockController).createNewChangePassword(password);
    }

    @Test
    public void checkInvalidPassword() {
        onView(withId(R.id.userPassword)).perform(typeText(""), closeSoftKeyboard());
        onView(withId(R.id.submitButton)).perform(click());

        verify(mockController, never()).createNewChangePassword(password);
    }
}
