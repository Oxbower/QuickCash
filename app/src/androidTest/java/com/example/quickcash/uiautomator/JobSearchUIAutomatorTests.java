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
//    ActivityScenario<JobSearch> activityScenario;
//    public String launcherPackage = "com.example.quickcash";
//    public int TIME_OUT = 5000;
//    UiDevice device;
//
//    @Before
//    public void setup() {
//        device = UiDevice.getInstance(getInstrumentation());
//        Context context = ApplicationProvider.getApplicationContext();
//        Intent launcherIntent = context.getPackageManager().getLaunchIntentForPackage(launcherPackage);
//        assert launcherIntent != null;
//        launcherIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
//        context.startActivity(launcherIntent);
//        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), TIME_OUT);
//        postings.add(new PostModel());
//        postings.add(new PostModel());
//        postings.get(0).setPostModel(
//                plunderGalleon,
//                "Tortuga",
//                "5",
//                "Weeks",
//                "Fixed",
//                "500",
//                "Arrrr",
//                "Manual Labour",
//                "5",
//                "Low"
//        );
//        postings.get(0).posterName = "James";
//        postings.get(1).setPostModel(
//                playGuitar,
//                "Where",
//                "2",
//                "Days",
//                "Fixed",
//                "100",
//                "FREEEEEEEEE BIRRRRRRRRRRRRRD YEAAAAAAAAAAAAAAAAAAAAAAAHHHHHHH",
//                "Babysitting",
//                "5",
//                "Low"
//        );
//        postings.get(1).posterName = "Kinsey";
//        favEmployers.add("Kinsey");
//        favJobTypes.add("Manual Labour");
//        favJobTypes.add("Yard Work");
//    }
//
//    @Test
//    public void checkNoFilter() throws UiObjectNotFoundException {
//        activityScenario = ActivityScenario.launch(JobSearch.class);
//        activityScenario.onActivity(activity -> {
//            activity.postings = postings;
//        });
//        UiScrollable postingsRecycler = new UiScrollable(new UiSelector().scrollable(false));
//        assertTrue(postingsRecycler.exists());
//        postingsRecycler.scrollIntoView(new UiSelector().text(postings.get(0).title));
//        assertTrue(device.findObject(new UiSelector().text(postings.get(0).title)).exists());
//        postingsRecycler.scrollIntoView(new UiSelector().text(postings.get(1).title));
//        assertTrue(device.findObject(new UiSelector().text(postings.get(1).title)).exists());
//    }
//
//    @Test
//    public void checkValidSearch() throws UiObjectNotFoundException {
//        activityScenario = ActivityScenario.launch(JobSearch.class);
//        activityScenario.onActivity(activity -> {
//            activity.postings = postings;
//        });
//        UiObject searchBar = device.findObject(new UiSelector().text("Search"));
//        searchBar.click();
//        searchBar.setText(plunderGalleon);
//        UiObject result = device.findObject(new UiSelector().text(plunderGalleon));
//        assertTrue(result.exists());
//    }
//
//    @Test
//    public void checkInvalidSearch() throws UiObjectNotFoundException {
//        activityScenario = ActivityScenario.launch(JobSearch.class);
//        activityScenario.onActivity(activity -> {
//            activity.postings = postings;
//        });
//        UiObject searchBar = device.findObject(new UiSelector().text("Search"));
//        searchBar.click();
//        String stealDecl = "Steal the Declaration of Independence";
//        searchBar.setText(stealDecl);
//        UiObject notFound = device.findObject(new UiSelector().text(":("));
//        assertTrue(notFound.exists());
//    }
//
//    @Test
//    public void checkJobPayFilter() throws UiObjectNotFoundException {
//        activityScenario = ActivityScenario.launch(JobSearch.class);
//        activityScenario.onActivity(activity -> {
//            activity.postings = postings;
//        });
//        UiObject hamburgerMenu = device.findObject(new UiSelector().resourceId(R.id.hamburgerMenu));
//        hamburgerMenu.click();
//        UiObject minPayField = device.findObject(new UiSelector().resourceId(R.id.minPay));
//        minPayField.click();
//        String minPay = "200";
//        minPayField.setText(minPay);
//        UiObject maxPayField = device.findObject(new UiSelector().resourceId(R.id.maxPay));
//        maxPayField.click();
//        String maxPay = "999";
//        maxPayField.setText(maxPay);
//        UiObject result1 = device.findObject(new UiSelector().text(plunderGalleon));
//        assertTrue(result1.exists());
//        UiObject result2 = device.findObject(new UiSelector().text(playGuitar));
//        assertFalse(result2.exists());
//    }
//
//    @Test
//    public void checkJobDurationFilter() throws UiObjectNotFoundException {
//        activityScenario = ActivityScenario.launch(JobSearch.class);
//        activityScenario.onActivity(activity -> {
//            activity.postings = postings;
//        });
//        UiObject hamburgerMenu = device.findObject(new UiSelector().resourceId(R.id.hamburgerMenu));
//        hamburgerMenu.click();
//        UiObject minDurationField = device.findObject(new UiSelector().resourceId(R.id.minDuration));
//        minDurationField.click();
//        String minDuration = "4";
//        minDurationField.setText(minDuration);
//        UiObject maxDurationField = device.findObject(new UiSelector().resourceId(R.id.maxduration));
//        maxDurationField.click();
//        String maxDuration = "50";
//        maxDurationField.setText(maxDuration);
//        UiObject result1 = device.findObject(new UiSelector().text(playGuitar));
//        assertTrue(result1.exists());
//        UiObject result2 = device.findObject(new UiSelector().text(plunderGalleon));
//        assertFalse(result2.exists());
//    }
//
//    @Test
//    public void checkFavEmployers() throws UiObjectNotFoundException {
//        activityScenario = ActivityScenario.launch(JobSearch.class);
//        activityScenario.onActivity(activity -> {
//            activity.postings = postings;
//            activity.favEmployers = favEmployers;
//        });
//        UiObject hamburgerMenu = device.findObject(new UiSelector().resourceId(R.id.hamburgerMenu));
//        hamburgerMenu.click();
//        UiObject favEmpl = device.findObject(new UiSelector().text("Favourite Employers"));
//        favEmpl.click();
//        UiObject result1 = device.findObject(new UiSelector().text(playGuitar));
//        assertTrue(result1.exists());
//        UiObject result2 = device.findObject(new UiSelector().text(plunderGalleon));
//        assertFalse(result2.exists());
//    }
//
//    @Test
//    public void checkFavTypes() throws UiObjectNotFoundException {
//        activityScenario = ActivityScenario.launch(JobSearch.class);
//        activityScenario.onActivity(activity -> {
//            activity.postings = postings;
//            activity.favJobTypes
//        });
//        UiObject hamburgerMenu = device.findObject(new UiSelector().resourceId(R.id.hamburgerMenu));
//        hamburgerMenu.click();
//        UiObject favEmpl = device.findObject(new UiSelector().text("Favourite Job Types"));
//        favEmpl.click();
//        UiObject result1 = device.findObject(new UiSelector().text(plunderGalleon));
//        assertTrue(result1.exists());
//        UiObject result2 = device.findObject(new UiSelector().text(playGuitar));
//        assertFalse(result2.exists());
//    }
//
//    @Test
//    public void checkJobTypeFilter() throws UiObjectNotFoundException {
//        activityScenario = ActivityScenario.launch(JobSearch.class);
//        activityScenario.onActivity(activity -> {
//            activity.postings = postings;
//        });
//        UiObject hamburgerMenu = device.findObject(new UiSelector().resourceId(R.id.hamburgerMenu));
//        hamburgerMenu.click();
//        UiObject typeDropdown = device.findObject(new UiSelector().resourceId(R.id.jobTypeFilterDropdown));
//        typeDropdown.click();
//        List<UiObject2> categories = device.findObjects(By.res("android:id/text1"));
//        categories.get(2).click();
//        UiObject result1 = device.findObject(new UiSelector().text(plunderGalleon));
//        assertTrue(result1.exists());
//        UiObject result2 = device.findObject(new UiSelector().text(playGuitar));
//        assertFalse(result2.exists());
//    }
}
