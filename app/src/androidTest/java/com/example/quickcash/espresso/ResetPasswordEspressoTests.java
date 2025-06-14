package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import android.util.Log;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash.R;
import com.example.quickcash.activities.ForgotPassword;
import com.example.quickcash.activities.Login;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.TestConstants;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class ResetPasswordEspressoTests {
    @Rule
    public ActivityScenarioRule<ForgotPassword> activity = new ActivityScenarioRule<>(ForgotPassword.class);

    UserController mockController;
    FirebaseCallback<Object> mockResponse;

    private final String email = TestConstants.ValidUser.EMAIL;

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
            Log.e(EnvironmentConstants.ESPRESSO_TAG, "Failed to instantiate reset password mock controller. Aborting...");
            throw new Exception(String.format("Reset password espresso test aborted; mock failed, %s.", e));
        }
    }

    @Test
    public void checkIfForgotPasswordUIExists() {
        onView(withId(R.id.userEmail)).check(matches(isDisplayed()));
        onView(withId(R.id.resetBtn)).check(matches(isDisplayed()));
    }

    @Test
    public void checkValidEmail() {
        onView(withId(R.id.userEmail)).perform(typeText(email), closeSoftKeyboard());
        onView(withId(R.id.resetBtn)).perform(click());

        verify(mockController).createNewPasswordReset(email);
    }

    @Test
    public void checkInvalidEmail() {
        onView(withId(R.id.userEmail)).perform(typeText(""), closeSoftKeyboard());
        onView(withId(R.id.resetBtn)).perform(click());

        verify(mockController, never()).createNewPasswordReset(email);
    }
}
