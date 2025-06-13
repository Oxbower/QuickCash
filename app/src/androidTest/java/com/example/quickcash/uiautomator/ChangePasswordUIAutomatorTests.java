package com.example.quickcash.uiautomator;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.quickcash.controllers.UserController;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.EnvironmentConstants;
import com.example.quickcash.utils.constants.TestConstants;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class ChangePasswordUIAutomatorTests {
    @Rule
    public ActivityScenarioRule<ChangePassword> activity = new ActivityScenarioRule<>(ChangePassword.class);

    UserController mockController;
    FirebaseCallback<Object> mockResponse;

    private static final int LAUNCH_TIMEOUT = 5000;
    private UiDevice device;
    final String launcherPackage = "com.example.quickcash";
    private final String password = TestConstants.ValidUser.PASSWORD;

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

            device = UiDevice.getInstance(getInstrumentation());
            Context context = ApplicationProvider.getApplicationContext();
            Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(launcherPackage);
            assert launchIntent != null;
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(launchIntent);
            device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
        } catch (Exception e) {
            Log.e(EnvironmentConstants.UIAUTOMATOR_TAG, "Failed to instantiate login mock controller. Aborting...");
            throw new Exception(String.format("Login uiautomator test aborted; mock failed, %s.", e));
        }
    }

    @Test
    public void checkIfMovedToLogin() throws UiObjectNotFoundException {
        UiObject passwordBox = device.findObject(new UiSelector().text("New Password"));
        passwordBox.setText(password);
        UiObject submitButton = device.findObject(new UiSelector().text("Submit"));
        submitButton.clickAndWaitForNewWindow();

        UiObject loginButton = device.findObject(new UiSelector().textContains("Login"));
        assertTrue(loginButton.exists());
    }

    @Test
    public void invalidPasswordTest() throws UiObjectNotFoundException {
        UiObject passwordBox = device.findObject(new UiSelector().text("New Password"));
        passwordBox.setText("");
        UiObject submitButton = device.findObject(new UiSelector().text("Submit"));
        submitButton.click();

        UiObject invalidPasswordLabel = device.findObject(new UiSelector().textContains(EnvironmentConstants.INVALID_PASSWORD));
        assertTrue(invalidPasswordLabel.exists());
    }
}
