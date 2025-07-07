package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.util.Log;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash.R;
import com.example.quickcash.activities.PostingDetails;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class PostingDetailsEspressoTests {
    @Rule
    public ActivityScenarioRule<PostingDetails> activity =
            new ActivityScenarioRule<>(PostingDetails.class);

    private PostModel mockPost;
    private UserModel fakeUser;

    @Before
    public void setup() throws Exception {
        try {
            mockPost = mock(PostModel.class);
            PostModel.UniqueID uid = new PostModel().new UniqueID("user001", "abc123");
            mockPost.id           = uid;
            mockPost.title        = "Test Job";
            mockPost.address      = "123 Test St";
            mockPost.description  = "Clean kitchen";
            mockPost.category     = "Cleaning";
            mockPost.startDate    = "2025-07-10";
            mockPost.urgency      = "High";
            mockPost.rate         = "Hourly";
            mockPost.pay          = "50";
            mockPost.duration     = "2";
            mockPost.durationUnit = "Hours";

            when(mockPost.isActivated()).thenReturn(true);
            when(mockPost.isCompleted()).thenReturn(false);


            doAnswer(invocation -> {
                FirebaseCallback<PostModel> cb = invocation.getArgument(0);
                cb.onSuccess(new Response<>(true, mockPost, ResponseTypes.SUCCESS));
                return null;
            }).when(mockPost).readDocument(any(FirebaseCallback.class), eq(PostModel.class));

            fakeUser = new UserModel();
            fakeUser.setUserModel(
                    "email@example.com",
                    "pass",
                    "Test User",
                    "1234567890",
                    TestConstants.ValidUser.ROLE_EMPLOYEE
            );

            activity.getScenario().onActivity(act -> {
                act.setMockPostModel(mockPost);
                act.setMockUserModel(fakeUser);
            });

        } catch (Exception e) {
            Log.e("EspressoTest", "Setup failed", e);
            throw new Exception("PostingDetails Espresso setup failed.", e);
        }
    }

    @Test
    public void testEmployeeSeesCompleteButton() {

        activity.getScenario().onActivity(PostingDetails::renderUI);

        onView(withId(R.id.complete_button))
                .check(matches(isDisplayed()))
                .perform(click());

        verify(mockPost).updateCompletionStatus(
                any(FirebaseCallback.class),
                eq(mockPost.id.postId),
                eq(true)
        );
    }

    @Test
    public void testEmployeeSeesDeleteButtonAfterCompleted() {
        when(mockPost.isCompleted()).thenReturn(true);

        activity.getScenario().onActivity(PostingDetails::renderUI);

        onView(withId(R.id.delete_button))
                .check(matches(isDisplayed()))
                .perform(click());

        verify(mockPost).updateDeletedStatus(
                any(FirebaseCallback.class),
                eq(mockPost.id.postId),
                eq(true)
        );
    }

    @Test
    public void testEmployerSeesDeleteButtonForUnaccepted() {
        fakeUser.role = TestConstants.ValidUser.ROLE_EMPLOYER;
        when(mockPost.isActivated()).thenReturn(false);
        when(mockPost.isCompleted()).thenReturn(false);

        activity.getScenario().onActivity(PostingDetails::renderUI);

        onView(withId(R.id.delete_button))
                .check(matches(isDisplayed()))
                .perform(click());

        verify(mockPost).updateDeletedStatus(
                any(FirebaseCallback.class),
                eq(mockPost.id.postId),
                eq(true)
        );
    }

    @Test
    public void testEmployerSeesCompleteButtonForActiveJob() {
        fakeUser.role = TestConstants.ValidUser.ROLE_EMPLOYER;
        when(mockPost.isActivated()).thenReturn(true);
        when(mockPost.isCompleted()).thenReturn(false);

        activity.getScenario().onActivity(PostingDetails::renderUI);

        onView(withId(R.id.complete_button))
                .check(matches(isDisplayed()))
                .perform(click());

        verify(mockPost).updateCompletionStatus(
                any(FirebaseCallback.class),
                eq(mockPost.id.postId),
                eq(true)
        );
    }
}
