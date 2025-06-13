package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.allOf;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import android.util.Log;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash.R;
import com.example.quickcash.activities.Login;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.TestConstants;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class LoginEspressoTests {
    @Rule
    public ActivityScenarioRule<Login> activity = new ActivityScenarioRule<>(Login.class);

    UserController mockController;
    FirebaseCallback<Object> mockResponse;

    private final String email = TestConstants.ValidUser.EMAIL;
    private final String password = TestConstants.ValidUser.PASSWORD;
    private final String role = TestConstants.ValidUser.ROLE_EMPLOYEE;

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
    public void checkIfLoginUIExists() {
        onView(withId(R.id.loginEmail)).check(matches(isDisplayed()));
        onView(withId(R.id.loginPassword)).check(matches(isDisplayed()));
        onView(withId(R.id.loginRole)).check(matches(isDisplayed()));
        onView(withId(R.id.loginButton)).check(matches(isDisplayed()));
        onView(withId(R.id.forgotPasswordButton)).check(matches(isDisplayed()));
        onView(withId(R.id.createAccountButton)).check(matches(isDisplayed()));
    }

    @Test
    public void checkForgotPasswordButton() {
        onView(withId(R.id.forgotPasswordButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.TMP_FORGOT_PASSWORD)));
    }

    @Test
    public void checkCreateAccountButton() {
        onView(withId(R.id.createAccountButton)).perform(click());
        onView(withId(R.id.userName)).check(matches(isDisplayed()));
        onView(withId(R.id.userEmail)).check(matches(isDisplayed()));
        onView(withId(R.id.userPhone)).check(matches(isDisplayed()));
        onView(withId(R.id.userPassword)).check(matches(isDisplayed()));
        onView(withId(R.id.userRole)).check(matches(isDisplayed()));
        onView(withId(R.id.submitButton)).check(matches(isDisplayed()));
    }

    @Test
    public void checkValidLoginCredentials() {
        onView(withId(R.id.loginEmail)).perform(typeText(email), closeSoftKeyboard());
        onView(withId(R.id.loginPassword)).perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.loginRole)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(role))).perform(click());
        onView(withId(R.id.loginButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText("")));

        verify(mockController).createNewLogin(email, password, role);
    }

    @Test
    public void checkInvalidLoginEmail() {
        onView(withId(R.id.loginEmail)).perform(typeText(""), closeSoftKeyboard());
        onView(withId(R.id.loginPassword)).perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.loginRole)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(role))).perform(click());
        onView(withId(R.id.loginButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.INVALID_LOGIN)));

        verify(mockController, never()).createNewLogin("", password, role);
    }

    @Test
    public void checkInvalidLoginPassword() {
        onView(withId(R.id.loginEmail)).perform(typeText(email), closeSoftKeyboard());
        onView(withId(R.id.loginPassword)).perform(typeText(""), closeSoftKeyboard());
        onView(withId(R.id.loginRole)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(role))).perform(click());
        onView(withId(R.id.loginButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.INVALID_LOGIN)));

        verify(mockController, never()).createNewLogin(email, "", role);
    }

    @Test
    public void checkInvalidLoginRole() {
        activity.getScenario().onActivity(activity -> {
            activity.setStatusMessage(EnvironmentConstants.FAILED_AUTH);
        });

        onView(withId(R.id.loginEmail)).perform(typeText(email), closeSoftKeyboard());
        onView(withId(R.id.loginPassword)).perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.loginRole)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Employer"))).perform(click());
        onView(withId(R.id.loginButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.FAILED_AUTH)));

        verify(mockController).createNewLogin(email, password, "Employer");
    }
}
