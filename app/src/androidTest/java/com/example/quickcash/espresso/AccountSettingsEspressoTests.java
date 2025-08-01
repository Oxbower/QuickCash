package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.util.Log;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash.R;
import com.example.quickcash.activities.AccountSettings;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.firebase.AuthManager;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;

public class AccountSettingsEspressoTests {
    @Rule
    public ActivityScenarioRule<AccountSettings> activity = new ActivityScenarioRule<>(AccountSettings.class);

    private AuthManager mockAuthManager;
    private UserController mockController;

    public UserModel fakeEmployeeUser;
    public UserModel fakeEmployerUser;

    @Before
    public void setup() throws Exception {
        try {
            mockAuthManager = mock(AuthManager.class);
            when(mockAuthManager.getUID()).thenReturn(TestConstants.ValidUser.UID);
            mockController = mock(UserController.class);

            fakeEmployeeUser = mock(UserModel.class);
            fakeEmployeeUser.email = TestConstants.ValidUser.EMAIL;
            fakeEmployeeUser.password = TestConstants.ValidUser.PASSWORD;
            fakeEmployeeUser.name = TestConstants.ValidUser.NAME;
            fakeEmployeeUser.phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
            fakeEmployeeUser.role = TestConstants.ValidUser.ROLE_EMPLOYEE;
            fakeEmployeeUser.totalIncome = TestConstants.ValidUser.TOTAL_INCOME;
            fakeEmployeeUser.locationRadius = TestConstants.ValidUser.RADIUS;
            fakeEmployeeUser.setAuthManager(mockAuthManager);

            fakeEmployerUser = mock(UserModel.class);
            fakeEmployerUser.email = TestConstants.ValidUser.EMAIL;
            fakeEmployerUser.password = TestConstants.ValidUser.PASSWORD;
            fakeEmployerUser.name = TestConstants.ValidUser.NAME;
            fakeEmployerUser.phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
            fakeEmployerUser.role = TestConstants.ValidUser.ROLE_EMPLOYER;
            fakeEmployerUser.linkedPayPal = false;
            fakeEmployerUser.setAuthManager(mockAuthManager);
        } catch (Exception e) {
            Log.e(EnvironmentConstants.ESPRESSO_TAG, "Failed to instantiate mock controller. Aborting...");
            throw new Exception(String.format("Account settings espresso tests aborted; mock failed, %s.", e));
        }
    }

    @Test
    public void checkIfSettingsUIExists() {
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockController, fakeEmployeeUser));
        onView(withId(R.id.appLogo)).check(matches(isDisplayed()));
        onView(withId(R.id.logoutButton)).check(matches(isDisplayed()));
        onView(withId(R.id.accountName)).check(matches(isDisplayed()));
        onView(withId(R.id.userPicture)).check(matches(isDisplayed()));
        onView(withId(R.id.homeButton)).check(matches(isDisplayed()));
        onView(withId(R.id.profileButton)).check(matches(isDisplayed()));
        onView(withId(R.id.postingsButton)).check(matches(isDisplayed()));
        onView(withId(R.id.editToggleButton)).check(matches(isDisplayed()));
        onView(withId(R.id.nameField)).check(matches(isDisplayed()));
        onView(withId(R.id.emailField)).check(matches(isDisplayed()));
        onView(withId(R.id.phoneField)).check(matches(isDisplayed()));
        onView(withId(R.id.radiusField)).check(matches(isDisplayed()));
        onView(withId(R.id.addPayPalButton)).check(matches(isDisplayed()));
    }

    @Test
    public void checkIfEditAllowed () {
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockController, fakeEmployeeUser));
        onView(withId(R.id.editToggleButton)).perform(click());
        onView(withId(R.id.nameField)).perform(replaceText(TestConstants.UpdatedUserInfo.NEW_NAME), closeSoftKeyboard());
        onView(withId(R.id.phoneField)).perform(replaceText(TestConstants.UpdatedUserInfo.NEW_PHONE), closeSoftKeyboard());
        onView(withId(R.id.radiusField)).perform(replaceText(TestConstants.UpdatedUserInfo.NEW_RADIUS), closeSoftKeyboard());
        onView(withId(R.id.saveButton)).perform(click());

        verify(fakeEmployeeUser).updateUserInformation(any(FirebaseCallback.class), any(List.class), any(HashMap.class));

        onView(withId(R.id.nameField)).check(matches(withText(TestConstants.UpdatedUserInfo.NEW_NAME)));
        onView(withId(R.id.phoneField)).check(matches(withText(TestConstants.UpdatedUserInfo.NEW_PHONE)));
        onView(withId(R.id.radiusField)).check(matches(withText(TestConstants.UpdatedUserInfo.NEW_RADIUS)));
    }

    @Test
    public void checkIfEmployeeFavsExists() {
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockController, fakeEmployeeUser));
        onView(withId(R.id.favoriteJobTypes)).perform(scrollTo()).check(matches(isDisplayed()));
        onView(withId(R.id.favouriteUsersTitle)).check(matches(withText(FieldConstants.ROLE_TYPES.EMPLOYER)));
    }

    @Test
    public void checkIfEmployerFavsExists() {
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockController, fakeEmployerUser));
        onView(withId(R.id.favouriteUsersTitle)).check(matches(withText(FieldConstants.ROLE_TYPES.EMPLOYEE)));
    }

    @Test
    public void checkIfPayPalConnects() {
        fakeEmployerUser.linkedPayPal = true;
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockController, fakeEmployerUser));
        onView(withId(R.id.addPayPalButton)).perform(click());
        onView(withId(R.id.addPayPalButton)).check(matches(withText(EnvironmentConstants.PAYPAL_LINKED)));
    }

    @Test
    public void checkNoPayPalRedirect() {
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockController, fakeEmployeeUser));
        onView(withId(R.id.postingsButton)).perform(click());
        onView(withId(R.id.accountDetailsTitle)).check(matches(isDisplayed()));
    }

//    @Test
//    public void checkWithPayPalRedirect() {
//        fakeEmployerUser.linkedPayPal = true;
//        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockController, fakeEmployerUser));
//        onView(withId(R.id.addPayPalButton)).perform(click());
//        onView(withId(R.id.postingsButton)).perform(click());
//        onView(withId(R.id.title)).check(matches(isDisplayed()));
//    }

    @Test
    public void checkLogoutRedirect() {
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockController, fakeEmployeeUser));
        onView(withId(R.id.logoutButton)).perform(click());
        verify(mockController).logout();
        onView(withId(R.id.loginEmail)).check(matches(isDisplayed()));
    }
}
