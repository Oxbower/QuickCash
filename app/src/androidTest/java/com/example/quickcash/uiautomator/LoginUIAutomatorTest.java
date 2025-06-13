package com.example.quickcash.uiautomator;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.quickcash.activities.Login;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.TestConstants;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class LoginUIAutomatorTest {
    @Rule
    public ActivityScenarioRule<Login> activity = new ActivityScenarioRule<>(Login.class);

    UserController mockController;
    FirebaseCallback<Object> mockResponse;

    private static final int LAUNCH_TIMEOUT = 5000;
    private UiDevice device;
    final String launcherPackage = "com.example.quickcash";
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
    public void checkIfMovedToAccountCreation() throws UiObjectNotFoundException {
        UiObject createAccountButton = device.findObject(new UiSelector().text("Create an Account"));
        createAccountButton.clickAndWaitForNewWindow();

        UiObject accountButton = device.findObject(new UiSelector().text("Create Account"));
        assertTrue(accountButton.exists());
    }

    @Test
    public void checkIfMovedToDashboard() throws UiObjectNotFoundException {
        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        emailBox.setText(email);
        UiObject passwordBox = device.findObject(new UiSelector().text("Password"));
        passwordBox.setText(password);
        UiObject roleSpinner = device.findObject(new UiSelector().text("Select your role"));
        roleSpinner.click();
        UiObject employeeRole = device.findObject(new UiSelector().resourceId("android:id/text1").text(role));
        employeeRole.click();
        UiObject loginButton = device.findObject(new UiSelector().text("Login"));
        loginButton.clickAndWaitForNewWindow();

        //verify(mockController, never()).createNewLogin(email, password, role);
        //Mockito.when(mockAuth.signInWithEmailAndPassword(email, password)).thenReturn(successTask);
        UiObject welcomeLabel = device.findObject(new UiSelector().textContains("Dashboard Activity"));
        assertTrue(welcomeLabel.exists());
    }

    @Test
    public void failedLoginTest() throws UiObjectNotFoundException {
        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        emailBox.setText(email);
        UiObject passwordBox = device.findObject(new UiSelector().text("Password"));
        passwordBox.setText(password);
        UiObject roleSpinner = device.findObject(new UiSelector().text("Select your role"));
        roleSpinner.click();
        UiObject employeeRole = device.findObject(new UiSelector().resourceId("android:id/text1").text(role));
        employeeRole.click();
        UiObject registerButton = device.findObject(new UiSelector().text("Login"));
        registerButton.click();

        //verify(mockController, never()).createNewLogin(email, password, role);
        //Mockito.when(mockAuth.signInWithEmailAndPassword(email, password)).thenReturn(failTask);
        UiObject invalidLoginLabel = device.findObject(new UiSelector().textContains(EnvironmentConstants.INVALID_LOGIN));
        assertTrue(invalidLoginLabel.exists());
    }
}