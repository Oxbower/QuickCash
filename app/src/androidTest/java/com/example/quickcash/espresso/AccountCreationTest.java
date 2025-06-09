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
import com.example.quickcash.activities.AccountCreation;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.EnvironmentConstants;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class AccountCreationTest {
    @Rule
    public ActivityScenarioRule<AccountCreation> activity = new ActivityScenarioRule<>(AccountCreation.class);

    UserController mockController;
    FirebaseCallback<Object> mockResponse;

    private final String fullName = "Name";
    private final String email = "123456@example.com";
    private final String password = "a0(-=tT7dsa}";
    private final String phone = "1234567890";
    private final String role = "Employer";

    @Before
    public void setup() throws Exception {
        try {
            mockController = mock(UserController.class);
            mockResponse = new FirebaseCallback<Object>() {
                @Override
                public void onSuccess(Object data) {
                }

                @Override
                public void onError(Exception e) {
                }
            };

            mockController.setCallback(mockResponse);
            activity.getScenario().onActivity(activity -> {
               activity.dependencyInjection(mockController);
            });
        } catch (Exception e) {
            Log.e(EnvironmentConstants.ESPRESSO_TAG, "Failed to instantiate email mock controller. Aborting...");
            throw new Exception(String.format("Account espresso test aborted; mock failed, %s.", e));
        }
    }

    @Test
    public void checkIfUIExists() {
        onView(withId(R.id.userName)).check(matches(isDisplayed()));
        onView(withId(R.id.userEmail)).check(matches(isDisplayed()));
        onView(withId(R.id.userPhone)).check(matches(isDisplayed()));
        onView(withId(R.id.userPassword)).check(matches(isDisplayed()));
        onView(withId(R.id.userRole)).check(matches(isDisplayed()));
        onView(withId(R.id.submitButton)).check(matches(isDisplayed()));
    }

    @Test
    public void checkLoginButton() {
        onView(withId(R.id.loginButton)).perform(click());
        onView(withId(R.id.loginEmail)).check(matches(isDisplayed()));
        onView(withId(R.id.loginPassword)).check(matches(isDisplayed()));
        onView(withId(R.id.loginRole)).check(matches(isDisplayed()));
        onView(withId(R.id.loginButton)).check(matches(isDisplayed()));
        onView(withId(R.id.forgotPasswordButton)).check(matches(isDisplayed()));
        onView(withId(R.id.createAccountButton)).check(matches(isDisplayed()));
    }

    @Test
    public void checkValidAccount() {
        onView(withId(R.id.userName)).perform(typeText(fullName), closeSoftKeyboard());
        onView(withId(R.id.userEmail)).perform(typeText(email), closeSoftKeyboard());
        onView(withId(R.id.userPhone)).perform(typeText(phone), closeSoftKeyboard());
        onView(withId(R.id.userPassword)).perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.userRole)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(role))).perform(click());
        onView(withId(R.id.submitButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText("")));

        verify(mockController).createNewUser(email, password, fullName, phone, role);
    }

    @Test
    public void checkInvalidName() {
        onView(withId(R.id.userName)).perform(typeText(""), closeSoftKeyboard());
        onView(withId(R.id.userEmail)).perform(typeText(email), closeSoftKeyboard());
        onView(withId(R.id.userPhone)).perform(typeText(phone), closeSoftKeyboard());
        onView(withId(R.id.userPassword)).perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.userRole)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(role))).perform(click());
        onView(withId(R.id.submitButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.INVALID_NAME+"\n")));

        verify(mockController, never()).createNewUser(email, password, fullName, phone, role);
    }

    @Test
    public void checkInvalidNumber() {
        onView(withId(R.id.userName)).perform(typeText(fullName), closeSoftKeyboard());
        onView(withId(R.id.userEmail)).perform(typeText(email), closeSoftKeyboard());
        onView(withId(R.id.userPhone)).perform(typeText("123456"), closeSoftKeyboard());
        onView(withId(R.id.userPassword)).perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.userRole)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(role))).perform(click());
        onView(withId(R.id.submitButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.INVALID_NUMBER+"\n")));

        verify(mockController, never()).createNewUser(email, password, fullName, phone, role);
    }

    @Test
    public void checkInvalidEmail() {
        onView(withId(R.id.userName)).perform(typeText(fullName), closeSoftKeyboard());
        onView(withId(R.id.userEmail)).perform(typeText("a@gmail"), closeSoftKeyboard());
        onView(withId(R.id.userPhone)).perform(typeText(phone), closeSoftKeyboard());
        onView(withId(R.id.userPassword)).perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.userRole)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(role))).perform(click());
        onView(withId(R.id.submitButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.INVALID_EMAIL+"\n")));

        verify(mockController, never()).createNewUser(email, password, fullName, phone, role);
    }

    @Test
    public void checkInvalidPassword() {
        onView(withId(R.id.userName)).perform(typeText(fullName), closeSoftKeyboard());
        onView(withId(R.id.userEmail)).perform(typeText(email), closeSoftKeyboard());
        onView(withId(R.id.userPhone)).perform(typeText(phone), closeSoftKeyboard());
        onView(withId(R.id.userPassword)).perform(typeText("1"), closeSoftKeyboard());
        onView(withId(R.id.userRole)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(role))).perform(click());
        onView(withId(R.id.submitButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.INVALID_PASSWORD+"\n")));

        verify(mockController, never()).createNewUser(email, password, fullName, phone, role);
    }

    @Test
    public void checkInvalidRole() {
        onView(withId(R.id.userName)).perform(typeText(fullName), closeSoftKeyboard());
        onView(withId(R.id.userEmail)).perform(typeText(email), closeSoftKeyboard());
        onView(withId(R.id.userPhone)).perform(typeText(phone), closeSoftKeyboard());
        onView(withId(R.id.userPassword)).perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.submitButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.INVALID_ROLE+"\n")));

        verify(mockController, never()).createNewUser(email, password, fullName, phone, role);
    }
}
