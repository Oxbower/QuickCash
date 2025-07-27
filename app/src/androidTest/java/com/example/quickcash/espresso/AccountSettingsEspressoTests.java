package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.util.Log;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash.R;
import com.example.quickcash.activities.AccountSettings;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.firebase.AuthManager;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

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

            fakeEmployeeUser = new UserModel();
            fakeEmployerUser = new UserModel();

            fakeEmployeeUser.setUserModel(
                    TestConstants.ValidUser.EMAIL,
                    TestConstants.ValidUser.PASSWORD,
                    TestConstants.ValidUser.NAME,
                    TestConstants.ValidUser.PHONE_NUMBER,
                    TestConstants.ValidUser.ROLE_EMPLOYEE);
            fakeEmployerUser.setUserModel(
                    TestConstants.ValidUser.EMAIL,
                    TestConstants.ValidUser.PASSWORD,
                    TestConstants.ValidUser.NAME,
                    TestConstants.ValidUser.PHONE_NUMBER,
                    TestConstants.ValidUser.ROLE_EMPLOYER);

            fakeEmployerUser.setAuthManager(mockAuthManager);
            fakeEmployeeUser.setAuthManager(mockAuthManager);

            activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockAuthManager, mockController, fakeEmployeeUser));
        } catch (Exception e) {
            Log.e(EnvironmentConstants.ESPRESSO_TAG, "Failed to instantiate mock controller. Aborting...");
            throw new Exception(String.format("Account settings espresso tests aborted; mock failed, %s.", e));
        }
    }

    @Test
    public void checkIfSettingsUIExists() {
        onView(withId(R.id.topBar)).check(matches(isDisplayed()));
        onView(withId(R.id.appLogo)).check(matches(isDisplayed()));
        onView(withId(R.id.logoutButton)).check(matches(isDisplayed()));
        onView(withId(R.id.bottomBar)).check(matches(isDisplayed()));
        onView(withId(R.id.homeButton)).check(matches(isDisplayed()));
        onView(withId(R.id.profileButton)).check(matches(isDisplayed()));
        onView(withId(R.id.postingsButton)).check(matches(isDisplayed()));
        onView(withId(R.id.editButton)).check(matches(isDisplayed()));
        onView(withId(R.id.accountName)).check(matches(isDisplayed()));
        onView(withId(R.id.nameField)).check(matches(isDisplayed()));
        onView(withId(R.id.emailField)).check(matches(isDisplayed()));
        onView(withId(R.id.phoneField)).check(matches(isDisplayed()));
        onView(withId(R.id.userPicture)).check(matches(isDisplayed()));
        onView(withId(R.id.addPayPalButton)).check(matches(isDisplayed()));
        onView(withId(R.id.userRating)).check(matches(isDisplayed()));
    }

    @Test
    public void checkIfEditNotAllowed () {
        onView(withId(R.id.saveButton)).check(matches(not(isEnabled())));
    }

    @Test
    public void checkIfEditAllowed () {
        onView(withId(R.id.editButton)).perform(click());
        onView(withId(R.id.saveButton)).check(matches(isEnabled()));
        onView(withId(R.id.saveButton)).perform(click());

        verify(mockController).updateAccountInformation();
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
    public void checkLogoutRedirect() {
        onView(withId(R.id.logoutButton)).perform(click());
        verify(mockController).logout();
        onView(withId(R.id.loginEmail)).check(matches(isDisplayed()));
    }
}
