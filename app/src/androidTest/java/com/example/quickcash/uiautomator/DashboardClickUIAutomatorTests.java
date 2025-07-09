package com.example.quickcash.uiautomator;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.fail;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.Until;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class DashboardClickUIAutomatorTests {

    private static final int TIMEOUT = 5000;
    private static final String PACKAGE_NAME = "com.example.quickcash";

    private UiDevice device;

    @Before
    public void setUp() {
        device = UiDevice.getInstance(getInstrumentation());

        device.pressHome();
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME);

        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(intent);
        }

        device.wait(Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)), TIMEOUT);

        login();
    }

    public void login() {
        UiObject2 allowLocationServiceButton = device.wait(
                Until.findObject(By.text("Only this time")),
                5000
        );
        if (allowLocationServiceButton != null) {
            allowLocationServiceButton.click();
        }

        UiObject2 emailField = device.wait(Until.findObject(By.text("Email")), 3000);
        if (emailField != null) emailField.setText("mark.s@dal.ca");
        else fail();

        UiObject2 passwordField = device.wait(Until.findObject(By.text("Password")), 3000);
        if (passwordField != null) passwordField.setText("123!@#abcABC");
        else fail();

        UiObject2 roleField = device.wait(Until.findObject(By.text("Select your role")), 3000);
        if (roleField != null) roleField.click();
        else fail();

        UiObject2 roleOption = device.wait(Until.findObject(By.text("Employer")), 3000);
        if (roleOption != null) roleOption.click();
        else fail();

        UiObject2 loginButton = device.wait(Until.findObject(By.text("Login")), 6000);
        if (loginButton != null) loginButton.click();
        else fail();
    }

    @Test
    public void clickOnPostFlow() {
        UiObject2 post = device.wait(Until.findObject(By.text("Witcher Needed!!!!!")), 3000);
        if (post != null) post.click();
        else fail();
    }

    @Test
    public void clickOnCreatePostFlow() {
        UiObject2 postingsButton = device.wait(
                Until.findObject(By.res(PACKAGE_NAME + ":id/postingsButton")), 3000
        );
        if (postingsButton != null) postingsButton.click();
        else fail();
    }

    @After
    public void logout() throws Exception {
        UiObject2 postingsButton = device.wait(
                Until.findObject(By.res(PACKAGE_NAME + ":id/profileButton")), 3000
        );
        if (postingsButton != null) postingsButton.click();

        UiObject2 logoutButton = device.wait(
                Until.findObject(By.res(PACKAGE_NAME + ":id/logoutButton")), 3000
        );
        if (logoutButton != null) logoutButton.click();
    }
}
