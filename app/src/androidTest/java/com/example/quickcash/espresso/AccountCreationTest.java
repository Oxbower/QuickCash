package com.example.quickcash.espresso;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import static androidx.test.espresso.Espresso.onView;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withSpinnerText;

import com.example.quickcash.R;
import com.example.quickcash.activities.AccountCreation;

import org.mockito.Mockito.*;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.After;

public class AccountCreationTest {
    @Rule
    public ActivityScenarioRule<AccountCreation> activity =
            new ActivityScenarioRule<>(AccountCreation.class);

    private String account = "123456@example.com";
    private String password = "123456";
    private String phone = "1234567890";
    private String name = "name";

    @Before
    public void setup() throws Exception{

    }

    @Test
    public void AccountInputTest(){
        onView(withId(R.id.userName)).perform(typeText(name)).closeSoftKeyboard();
        onView(withId(R.id.userEmail)).perform(typeText(account)).closeSoftKeyboard();
        onView(withId(R.id.userPassword)).perform(typeText(password)).closeSoftKeyboard();
        onView(withId(R.id.userPhone)).perform(typeText(phone)).closeSoftKeyboard();
        onView(withId(R.id.userRole)).perform(click());
        onView(withText("employer")).perform(click());
        onView(withId(R.id.userRole)).check(matches(withSpinnerText("employer")));
    }

    @After
    public void teardown() throws Exception{

    }
}
