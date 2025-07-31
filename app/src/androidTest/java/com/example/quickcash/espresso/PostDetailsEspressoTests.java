package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.util.Log;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash.R;
import com.example.quickcash.activities.PostDetails;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.List;

public class PostDetailsEspressoTests {
    @Rule
    public ActivityScenarioRule<PostDetails> activity = new ActivityScenarioRule<>(PostDetails.class);

    private PostModel mockPost;
    private UserModel mockUser;

    public void mockPostCallback(PostModel post) {
        doAnswer(invocation -> {
            FirebaseCallback<PostModel> callback = invocation.getArgument(0);
            callback.onSuccess(new Response<>(true, post, ResponseTypes.SUCCESS));
            return null;
        }).when(mockPost).readDocument(any(FirebaseCallback.class), any(List.class), eq(PostModel.class));
    }

    public void mockUserCallback(UserModel user) {
        doAnswer(invocation -> {
            FirebaseCallback<UserModel> callback = invocation.getArgument(0);
            callback.onSuccess(new Response<>(true, user, ResponseTypes.SUCCESS));
            return null;
        }).when(mockUser).readDocument(any(FirebaseCallback.class), any(List.class), eq(UserModel.class));
    }

    @Before
    public void setup() throws Exception {
        try {
            mockPost = mock(PostModel.class);
            mockPost.id = new PostModel().new UniqueID(TestConstants.JobPost.POSTER_ID, "abc123");
            mockPost.title = TestConstants.JobPost.TITLE;
            mockPost.address = TestConstants.JobPost.ADDRESS;
            mockPost.description = TestConstants.JobPost.DESCRIPTION;
            mockPost.category = TestConstants.JobPost.JOB_TYPE;
            mockPost.startDate = TestConstants.JobPost.START_DATE;
            mockPost.urgency = TestConstants.JobPost.URGENCY;
            mockPost.rate = TestConstants.JobPost.RATE;
            mockPost.pay = TestConstants.JobPost.PAY;
            mockPost.duration = TestConstants.JobPost.DURATION;
            mockPost.durationUnit = TestConstants.JobPost.DURATION_UNIT;
            mockPost.employeeId = TestConstants.JobPost.EMPLOYEE_ID;
            mockPost.employerId = TestConstants.JobPost.POSTER_ID;

            when(mockPost.isAccepted()).thenReturn(true);
            when(mockPost.isCompleted()).thenReturn(true);
            mockPostCallback(mockPost);

            mockUser = mock(UserModel.class);
            mockUser.email = TestConstants.ValidUser.EMAIL;
            mockUser.password = TestConstants.ValidUser.PASSWORD;
            mockUser.name = TestConstants.ValidUser.NAME;
            mockUser.phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
            mockUser.role = TestConstants.ValidUser.ROLE_EMPLOYEE;
            mockUser.upRatings = TestConstants.UserRatingConstants.moreRatings;
            mockUser.downRatings = TestConstants.UserRatingConstants.fewerRatings;
            mockUserCallback(mockUser);
        } catch (Exception e) {
            Log.e(EnvironmentConstants.ESPRESSO_TAG, "Setup failed", e);
            throw new Exception("PostingDetails Espresso setup failed.", e);
        }
    }

    @Test
    public void testEmployeeSeesAcceptButton() {
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockPost, mockUser, false));
        onView(withId(R.id.acceptButton)).check(matches(isDisplayed())).perform(click());
        onView(withId(R.id.deleteButton)).check(matches(not(isDisplayed())));
        onView(withId(R.id.ratingFragment)).check(matches(not(isDisplayed())));

        verify(mockPost).updateAcceptedTag(any(FirebaseCallback.class), any(AuthManager.class));
    }

    @Test
    public void testEmployerSeesDeleteButton() {
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockPost, mockUser, true));
        onView(withId(R.id.acceptButton)).check(matches(not(isDisplayed())));
        onView(withId(R.id.deleteButton)).check(matches(isDisplayed())).perform(click());
        onView(withId(R.id.ratingFragment)).check(matches(not(isDisplayed())));

        verify(mockPost).updateDeletedTag(any(FirebaseCallback.class));
    }

    @Test
    public void testEmployerDeletePost() {
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockPost, mockUser, true));
        onView(withId(R.id.deleteButton)).check(matches(isDisplayed())).perform(click());

        verify(mockPost).updateDeletedTag(any(FirebaseCallback.class));
    }

    @Test
    public void testEmployeeAcceptPost() {
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockPost, mockUser, false));
        onView(withId(R.id.acceptButton)).check(matches(isDisplayed())).perform(click());

        verify(mockPost).updateAcceptedTag(any(FirebaseCallback.class), any(AuthManager.class));
    }

    @Test
    public void testUserSeesRatingFragment() {
        mockPost.completed = true;
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockPost, mockUser, true));
        onView(withId(R.id.acceptButton)).check(matches(not(isDisplayed())));
        onView(withId(R.id.deleteButton)).check(matches(not(isDisplayed())));
        onView(withId(R.id.ratingFragment)).check(matches(isDisplayed()));
    }

    @Test
    public void testUserPositiveRating() {
        mockPost.completed = true;
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockPost, mockUser, false));
        onView(withId(R.id.positiveButton)).perform(scrollTo()).check(matches(isDisplayed()));
        onView(withId(R.id.positiveButton)).check(matches(isDisplayed())).perform(click());
        verify(mockUser).updateRating(any(FirebaseCallback.class), any(List.class), any(String.class));
        onView(withId(R.id.ratingHeading)).check(matches(withText(R.string.rating_thanks)));
    }

    @Test
    public void testUserNegativeRating() {
        mockPost.completed = true;
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockPost, mockUser, false));
        onView(withId(R.id.negativeButton)).perform(scrollTo()).check(matches(isDisplayed()));
        onView(withId(R.id.negativeButton)).check(matches(isDisplayed())).perform(click());
        verify(mockUser).updateRating(any(FirebaseCallback.class), any(List.class), any(String.class));
        onView(withId(R.id.ratingHeading)).check(matches(withText(R.string.rating_thanks)));
    }
}
