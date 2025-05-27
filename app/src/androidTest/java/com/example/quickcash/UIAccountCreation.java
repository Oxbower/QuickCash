package com.example.quickcash;

import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash.Activities.AccountCreationActivity;

import org.junit.Rule;

public class UIAccountCreation {
    @Rule
    public ActivityScenarioRule<AccountCreationActivity> AccountCreationActivity =
            new ActivityScenarioRule<>(AccountCreationActivity.class);
}
