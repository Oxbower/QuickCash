package com.example.quickcash;

import static androidx.test.espresso.Espresso;
import static androidx.test.espresso.matcher.viewMatchers.withId;
import static androidx.test.ext.junit.rules.ActivityScenarioRule;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;

import com.example.quickcash.Activities.AccountCreationActivity;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.After;

public class UIAccountCreation {
    @Rule
    public ActivityScenarioRule<AccountCreationActivity> AccountCreationActivity =
            new ActivityScenarioRule<>(AccountCreationActivity.class);

    private String account = "123456@example.com";
    private String password = "123456";
    private String phone = "1234567890";
    private String name = "name";

    @Before
    public void setup() throws Exception{

    }

    @Test

    public void AccountInputTest(){
        onView(withId(com.example.quickcash.R.id.userName)).perform(typeText(name)),closeSoftKeyboard();
        onView(withId(com.example.quickcash.R.id.userEmail)).perform(typeText(account)),closeSoftKeyboard();
        onView(withId(com.example.quickcash.R.id.userPassword)).perform(typeText(password)),closeSoftKeyboard();
        onView(withId(com.example.quickcash.R.id.userPhone)).perform(typeText(phone)),closeSoftKeyboard();
        onView(withId(R.id.userTypeSpinner)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Worker"))).perform(click());
        onView(withId(R.id.userRole))
                .check(matches(withSpinnerText(containsString("Worker"))));

        onView(withId(R.id.create)).perform(click());


    }

    @After
    public void teardown() throws Exception{

    }
}
