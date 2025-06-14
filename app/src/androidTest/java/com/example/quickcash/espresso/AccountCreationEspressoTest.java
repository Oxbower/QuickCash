package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isCompletelyDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.allOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash.R;
import com.example.quickcash.activities.AccountCreation;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.lib.Logger;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class AccountCreationEspressoTest {
    @Rule
    public ActivityScenarioRule<AccountCreation> activity = new ActivityScenarioRule<>(AccountCreation.class);

    private UserController mockController;
    private AuthManager mockAuthManager;

    private final String fullName = TestConstants.ValidUser.NAME;
    private final String email = TestConstants.ValidUser.EMAIL;
    private final String password = TestConstants.ValidUser.PASSWORD;
    private final String phone = TestConstants.ValidUser.PHONE_NUMBER;
    private final String role = TestConstants.ValidUser.ROLE_EMPLOYEE;

    @Before
    public void setup() throws Exception {
        try {
            mockController = mock(UserController.class);
            mockAuthManager = mock(AuthManager.class);

            activity.getScenario().onActivity(activity -> {
               activity.dependencyInjection(mockAuthManager, mockController);
            });
        } catch (Exception e) {
            Logger.error(EnvironmentConstants.ESPRESSO_TAG, "Failed to instantiate email mock controller. Aborting...");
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

        verify(mockController).createNewUser(any(FirebaseCallback.class), any(UserModel.class));
    }

    @Test
    public void checkInvalidName() {
        onView(withId(R.id.userName)).perform(typeText(TestConstants.InvalidUser.NAME), closeSoftKeyboard());
        onView(withId(R.id.userEmail)).perform(typeText(email), closeSoftKeyboard());
        onView(withId(R.id.userPhone)).perform(typeText(phone), closeSoftKeyboard());
        onView(withId(R.id.userPassword)).perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.userRole)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(role))).perform(click());
        onView(withId(R.id.submitButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.INVALID_NAME+"\n")));

        verify(mockController, never()).createNewUser(any(FirebaseCallback.class), any(UserModel.class));
    }

    @Test
    public void checkInvalidNumber() {
        onView(withId(R.id.userName)).perform(typeText(fullName), closeSoftKeyboard());
        onView(withId(R.id.userEmail)).perform(typeText(email), closeSoftKeyboard());
        onView(withId(R.id.userPhone)).perform(typeText(TestConstants.InvalidUser.PHONE_NUMBER), closeSoftKeyboard());
        onView(withId(R.id.userPassword)).perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.userRole)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(role))).perform(click());
        onView(withId(R.id.submitButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.INVALID_NUMBER+"\n")));

        verify(mockController, never()).createNewUser(any(FirebaseCallback.class), any(UserModel.class));
    }

    @Test
    public void checkInvalidEmail() {
        onView(withId(R.id.userName)).perform(typeText(fullName), closeSoftKeyboard());
        onView(withId(R.id.userEmail)).perform(typeText(TestConstants.InvalidUser.EMAIL), closeSoftKeyboard());
        onView(withId(R.id.userPhone)).perform(typeText(phone), closeSoftKeyboard());
        onView(withId(R.id.userPassword)).perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.userRole)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(role))).perform(click());
        onView(withId(R.id.submitButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.INVALID_EMAIL+"\n")));

        verify(mockController, never()).createNewUser(any(FirebaseCallback.class), any(UserModel.class));
    }

    @Test
    public void checkInvalidPassword() {
        onView(withId(R.id.userName)).perform(typeText(fullName), closeSoftKeyboard());
        onView(withId(R.id.userEmail)).perform(typeText(email), closeSoftKeyboard());
        onView(withId(R.id.userPhone)).perform(typeText(phone), closeSoftKeyboard());
        onView(withId(R.id.userPassword)).perform(typeText(TestConstants.InvalidUser.PASSWORD), closeSoftKeyboard());
        onView(withId(R.id.userRole)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(role))).perform(click());
        onView(withId(R.id.submitButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.INVALID_PASSWORD+"\n")));

        verify(mockController, never()).createNewUser(any(FirebaseCallback.class), any(UserModel.class));
    }

    @Test
    public void checkInvalidRole() {
        onView(withId(R.id.userName)).perform(typeText(fullName), closeSoftKeyboard());
        onView(withId(R.id.userEmail)).perform(typeText(email), closeSoftKeyboard());
        onView(withId(R.id.userPhone)).perform(typeText(phone), closeSoftKeyboard());
        onView(withId(R.id.userPassword)).perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.submitButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(EnvironmentConstants.INVALID_ROLE+"\n")));

        verify(mockController, never()).createNewUser(any(FirebaseCallback.class), any(UserModel.class));
    }
}
