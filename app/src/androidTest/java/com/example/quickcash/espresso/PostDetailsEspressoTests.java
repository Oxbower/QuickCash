package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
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
    private UserModel fakeUser;

    public void mockCallback(PostModel post) {
        doAnswer(invocation -> {
            FirebaseCallback<PostModel> callback = invocation.getArgument(0);
            callback.onSuccess(new Response<>(true, post, ResponseTypes.SUCCESS));
            return null;
        }).when(mockPost).readDocument(any(FirebaseCallback.class), any(List.class), eq(PostModel.class));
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

            when(mockPost.isAccepted()).thenReturn(true);
            when(mockPost.isCompleted()).thenReturn(true);
            mockCallback(mockPost);

            fakeUser = new UserModel();
            fakeUser.setUserModel(
                    TestConstants.ValidUser.EMAIL,
                    TestConstants.ValidUser.PASSWORD,
                    TestConstants.ValidUser.NAME,
                    TestConstants.ValidUser.PHONE_NUMBER,
                    TestConstants.ValidUser.ROLE_EMPLOYEE,
                    TestConstants.ValidUser.UP_RATINGS,
                    TestConstants.ValidUser.DOWN_RATINGS);
        } catch (Exception e) {
            Log.e(EnvironmentConstants.ESPRESSO_TAG, "Setup failed", e);
            throw new Exception("PostingDetails Espresso setup failed.", e);
        }
    }

    @Test
    public void testEmployeeSeesAcceptButton() {
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockPost, false));
        onView(withId(R.id.acceptButton)).check(matches(isDisplayed())).perform(click());
        onView(withId(R.id.deleteButton)).check(matches(not(isDisplayed())));
        onView(withId(R.id.ratingFragment)).check(matches(not(isDisplayed())));

        verify(mockPost).updateAcceptedTag(any(FirebaseCallback.class), any(AuthManager.class));
    }

    @Test
    public void testEmployerSeesDeleteButton() {
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockPost, true));
        onView(withId(R.id.acceptButton)).check(matches(not(isDisplayed())));
        onView(withId(R.id.deleteButton)).check(matches(isDisplayed())).perform(click());
        onView(withId(R.id.ratingFragment)).check(matches(not(isDisplayed())));

        verify(mockPost).updateDeletedTag(any(FirebaseCallback.class));
    }

    @Test
    public void testEmployerDeletePost() {
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockPost, true));
        onView(withId(R.id.deleteButton)).check(matches(isDisplayed())).perform(click());

        verify(mockPost).updateDeletedTag(any(FirebaseCallback.class));
    }

    @Test
    public void testEmployeeAcceptPost() {
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockPost, false));
        onView(withId(R.id.acceptButton)).check(matches(isDisplayed())).perform(click());

        verify(mockPost).updateAcceptedTag(any(FirebaseCallback.class), any(AuthManager.class));
    }

    @Test
    public void testUserSeesRatingFragment() {
        mockPost.completed = true;
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockPost, true));
        onView(withId(R.id.acceptButton)).check(matches(not(isDisplayed())));
        onView(withId(R.id.deleteButton)).check(matches(not(isDisplayed())));
        onView(withId(R.id.ratingFragment)).check(matches(isDisplayed()));
    }

    @Test
    public void testUserPositiveRating() {
        mockPost.completed = true;
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockPost, false));
        onView(withId(R.id.positiveButton)).check(matches(isDisplayed())).perform(click());
        onView(withId(R.id.ratingHeading)).check(matches(withText(R.string.rating_thanks)));
        onView(withId(R.id.positiveRating)).check(matches(isDisplayed()));
    }

    @Test
    public void testUserNegativeRating() {
        mockPost.completed = true;
        activity.getScenario().onActivity(activity -> activity.dependencyInjection(mockPost, false));
        onView(withId(R.id.negativeButton)).check(matches(isDisplayed())).perform(click());
        onView(withId(R.id.ratingHeading)).check(matches(withText(R.string.rating_thanks)));
        onView(withId(R.id.negativeRating)).check(matches(isDisplayed()));
    }
}
