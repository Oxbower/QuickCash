package com.example.quickcash.uiautomator;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertTrue;

import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.Until;

import com.example.quickcash.activities.PostingDetails;

import org.junit.Before;
import org.junit.Test;

public class PostingDetailsUIAutomatorTests {
    private static final int TIMEOUT = 5000;
    private static final String PACKAGE_NAME = "com.example.quickcash";

    private UiDevice device;

    @Before
    public void setUp() {
        device = UiDevice.getInstance(getInstrumentation());


        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                PostingDetails.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra("posterId", "user01");
        intent.putExtra("postId",   "testPost");
        intent.putExtra("isEmployer", false);
        ApplicationProvider.getApplicationContext().startActivity(intent);


        device.wait(Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)), TIMEOUT);
    }

    @Test
    public void testCompleteButtonClickNavigatesToDashboard() {

        device.wait(Until.hasObject(By.res(PACKAGE_NAME, "complete_button")), TIMEOUT);

        UiObject2 completeBtn = device.findObject(
                By.res(PACKAGE_NAME, "complete_button"));
        assertTrue("Complete button should be visible", completeBtn != null);


        completeBtn.click();

        boolean navigated = device.wait(
                Until.hasObject(By.res(PACKAGE_NAME, "dashboard_welcome_message")),
                TIMEOUT);
        assertTrue("Did not navigate to Dashboard after clicking Complete", navigated);
    }
}
