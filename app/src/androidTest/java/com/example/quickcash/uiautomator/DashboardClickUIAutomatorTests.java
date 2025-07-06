package com.example.quickcash.uiautomator;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertNotNull;

import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.Until;

import com.example.quickcash.activities.Dashboard;

import org.junit.Before;
import org.junit.Test;

public class DashboardClickUIAutomatorTests {

    private static final int TIMEOUT = 5000;
    private static final String PACKAGE_NAME = "com.example.quickcash";

    private UiDevice device;

    @Before
    public void setUp() {
        device = UiDevice.getInstance(getInstrumentation());

        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), Dashboard.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra("DEBUG", false);
        intent.putExtra("testMode", true);
        ApplicationProvider.getApplicationContext().startActivity(intent);

        device.wait(Until.hasObject(By.pkg(PACKAGE_NAME).depth(0)), TIMEOUT);
    }

    @Test
    public void testClickJobTitleNavigatesToPostingDetails() {

        device.wait(Until.hasObject(By.res(PACKAGE_NAME, "activeJobsContent")), TIMEOUT);

        UiObject2 jobTitle = device.findObject(
                By.res(PACKAGE_NAME, "jobTitle").text("Travelling Companion")
        );

        assertNotNull("Job title not found in activeJobsContent", jobTitle);

        jobTitle.click();

        device.wait(Until.hasObject(By.res(PACKAGE_NAME, "complete_button")), TIMEOUT);
        UiObject2 detailsButton = device.findObject(By.res(PACKAGE_NAME, "complete_button"));
        assertNotNull("Failed to navigate to PostingDetails", detailsButton);
    }

}
