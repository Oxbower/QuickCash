package com.example.quickcash.uiautomator;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiScrollable;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.quickcash.R;
import com.example.quickcash.activities.JobSearch;
import com.example.quickcash.models.PostModel;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class JobSearchUIAutomatorTests {
    private final String plunderGalleon = "Plunder Spanish Galleon";
    private final String playGuitar = "Play a Better Guitar Solo Than Free Bird";
    private final ArrayList<PostModel> postings = new ArrayList<>();
    private final ArrayList<String> favEmployers = new ArrayList<>();
    private final ArrayList<String> favJobTypes = new ArrayList<>();
    ActivityScenario<JobSearch> activityScenario;
    public String launcherPackage = "com.example.quickcash";
    public int TIME_OUT = 5000;
    UiDevice device;

    @Before
    public void setup() {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent launcherIntent = context.getPackageManager().getLaunchIntentForPackage(launcherPackage);
        assert launcherIntent != null;
        launcherIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(launcherIntent);
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), TIME_OUT);
        postings.add(new PostModel());
        postings.add(new PostModel());
        postings.get(0).setPostModel(
                plunderGalleon,
                "Tortuga",
                "5",
                "Weeks",
                "Fixed",
                "500",
                "Arrrr",
                "Manual Labour",
                "5",
                "Low"
        );
        postings.get(0).posterName = "James";
        postings.get(1).setPostModel(
                playGuitar,
                "Where",
                "2",
                "Days",
                "Fixed",
                "100",
                "FREEEEEEEEE BIRRRRRRRRRRRRRD YEAAAAAAAAAAAAAAAAAAAAAAAHHHHHHH",
                "Babysitting",
                "5",
                "Low"
        );
        postings.get(1).posterName = "Kinsey";
        favEmployers.add("Kinsey");
        favJobTypes.add("Manual Labour");
        favJobTypes.add("Yard Work");
    }


}
