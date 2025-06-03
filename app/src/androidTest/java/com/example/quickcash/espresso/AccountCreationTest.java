package com.example.quickcash.espresso;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import static androidx.test.espresso.Espresso.onView;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withSpinnerText;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import android.util.Log;

import com.example.quickcash.R;
import com.example.quickcash.activities.AccountCreation;
import com.example.quickcash.controllers.AccountCreationController;
import com.example.quickcash.utils.constants.EnvironmentConstants;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.After;

public class AccountCreationTest {
    @Rule
    public ActivityScenarioRule<AccountCreation> activity =
            new ActivityScenarioRule<>(AccountCreation.class);

    AccountCreationController mockController;

    private final String account = "123456@example.com";
    private final String password = "12345678";
    private final String phone = "1234567890";
    private final String name = "name";

    @Before
    public void setup() throws Exception {
        try {
            mockController = mock(AccountCreationController.class);
            activity.getScenario().onActivity(actv -> {
                actv.controller = mockController;
            });
        } catch (Exception e) {
            Log.e(EnvironmentConstants.ESPRESSO_TAG, "Failed to instantiate mock controller. Aborting...");
            throw new Exception(String.format("Espresso Test Aborted mock failed, %s", e));
        }
    }

    @Test
    public void doesUIExistTest(){
        onView(withId(R.id.userName)).check(matches(isDisplayed()));
        onView(withId(R.id.userEmail)).check(matches(isDisplayed()));
        onView(withId(R.id.userPassword)).check(matches(isDisplayed()));
        onView(withId(R.id.userPhone)).check(matches(isDisplayed()));
        onView(withId(R.id.userRole)).check(matches(isDisplayed()));
        onView(withId(R.id.submitButton)).check(matches(isDisplayed()));
    }

    @Test
    public void accountValidInputTest(){
        onView(withId(R.id.userName)).perform(typeText(name), closeSoftKeyboard());
        onView(withId(R.id.userEmail)).perform(typeText(account), closeSoftKeyboard());
        onView(withId(R.id.userPassword)).perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.userPhone)).perform(typeText(phone), closeSoftKeyboard());
        onView(withId(R.id.userRole)).perform(click());
        onView(withText("employer")).perform(click());
        onView(withId(R.id.userRole)).check(matches(withSpinnerText("employer")));

        onView(withId(R.id.submitButton)).perform(click());

        verify(mockController).createNewUser(account, password, name, phone, "employer");
    }

    @Test
    public void accountInvalidNumberTest(){
        onView(withId(R.id.userName)).perform(typeText(name), closeSoftKeyboard());
        onView(withId(R.id.userEmail)).perform(typeText(account), closeSoftKeyboard());
        onView(withId(R.id.userPassword)).perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.userPhone)).perform(typeText("123456"), closeSoftKeyboard());
        onView(withId(R.id.userRole)).perform(click());
        onView(withText("employer")).perform(click());
        onView(withId(R.id.userRole)).check(matches(withSpinnerText("employer")));

        onView(withId(R.id.submitButton)).perform(click());

        verifyNoInteractions(mockController);
    }

    @Test
    public void accountInvalidEmailTest(){
        onView(withId(R.id.userName)).perform(typeText(name), closeSoftKeyboard());
        onView(withId(R.id.userEmail)).perform(typeText("a@gmail"), closeSoftKeyboard());
        onView(withId(R.id.userPassword)).perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.userPhone)).perform(typeText(phone), closeSoftKeyboard());
        onView(withId(R.id.userRole)).perform(click());
        onView(withText("employer")).perform(click());
        onView(withId(R.id.userRole)).check(matches(withSpinnerText("employer")));

        onView(withId(R.id.submitButton)).perform(click());

        verifyNoInteractions(mockController);
    }

    @Test
    public void accountInvalidPasswordTest(){
        onView(withId(R.id.userName)).perform(typeText(name), closeSoftKeyboard());
        onView(withId(R.id.userEmail)).perform(typeText(account), closeSoftKeyboard());
        onView(withId(R.id.userPassword)).perform(typeText("1"), closeSoftKeyboard());
        onView(withId(R.id.userPhone)).perform(typeText(phone), closeSoftKeyboard());
        onView(withId(R.id.userRole)).perform(click());
        onView(withText("employer")).perform(click());
        onView(withId(R.id.userRole)).check(matches(withSpinnerText("employer")));

        onView(withId(R.id.submitButton)).perform(click());

        verifyNoInteractions(mockController);
    }
}
