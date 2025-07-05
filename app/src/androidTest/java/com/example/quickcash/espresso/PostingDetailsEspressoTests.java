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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.util.Log;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.quickcash.R;
import com.example.quickcash.activities.PostingDetails;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.env.ResponseTypes;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class PostingDetailsEspressoTests {
    @Rule
    public ActivityScenarioRule<PostingDetails> activity = new ActivityScenarioRule<>(PostingDetails.class);

    private PostModel mockPost;
    private UserModel mockUser;

    @Before
    public void setup() throws Exception {
        try {
            mockPost = mock(PostModel.class);
            mockUser = mock(UserModel.class);

            PostModel.UniqueID uid = new PostModel().new UniqueID("user001", "abc123");
            when(mockPost.id).thenReturn(uid);
            when(mockPost.title).thenReturn("Test Job");
            when(mockPost.address).thenReturn("123 Test St");
            when(mockPost.description).thenReturn("Clean kitchen");
            when(mockPost.isActivated()).thenReturn(true);
            when(mockPost.isCompleted()).thenReturn(false);
            when(mockPost.deleted).thenReturn(false);

            doAnswer(invocation -> {
                FirebaseCallback<PostModel> callback = invocation.getArgument(0);
                callback.onSuccess(new Response<>(true, mockPost, ResponseTypes.SUCCESS));
                return null;
            }).when(mockPost).readDocument(any(FirebaseCallback.class), eq(PostModel.class));

            activity.getScenario().onActivity(activity -> {
                activity.setMockPostModel(mockPost);
                activity.setMockUserModel(mockUser);
            });
        } catch (Exception e) {
            Log.e("EspressoTest", "Setup failed", e);
            throw new Exception("PostingDetails Espresso test setup failed.", e);
        }
    }

    @Test
    public void testEmployeeSeesCompleteButton() {
        when(mockPost.isActivated()).thenReturn(true);
        when(mockPost.isCompleted()).thenReturn(false);
        when(mockUser.role).thenReturn("employee");

        activity.getScenario().onActivity(activity -> {
            activity.renderUI(mockPost);
        });

        onView(withId(R.id.complete_button))
                .check(matches(isDisplayed()));

        onView(withId(R.id.complete_button)).perform(click());
        verify(mockPost).updateCompletionStatus(any(), eq(mockPost.id.postId), eq(true));
    }

    @Test
    public void testEmployeeSeesDeleteButton() {
        when(mockPost.isActivated()).thenReturn(true);
        when(mockPost.isCompleted()).thenReturn(true);
        when(mockUser.role).thenReturn("employee");

        activity.getScenario().onActivity(activity -> {
            activity.renderUI(mockPost);
        });

        onView(withId(R.id.delete_button))
                .check(matches(isDisplayed()));
        onView(withId(R.id.delete_button)).perform(click());
        verify(mockPost).updateCompletionStatus(any(), eq(mockPost.id.postId), eq(true));
    }

    @Test
    public void testEmployerSeesDeleteButton() {
        when(mockPost.isActivated()).thenReturn(false);
        when(mockPost.isCompleted()).thenReturn(false);
        when(mockUser.role).thenReturn("employer");

        activity.getScenario().onActivity(activity -> {
            activity.renderUI(mockPost);
        });

        onView(withId(R.id.delete_button))
                .check(matches(isDisplayed()));
        onView(withId(R.id.complete_button)).perform(click());
        verify(mockPost).updateCompletionStatus(any(), eq(mockPost.id.postId), eq(true));
    }

    @Test
    public void testEmployerSeesCompleteButton() {
        when(mockPost.isActivated()).thenReturn(true);
        when(mockPost.isCompleted()).thenReturn(false);
        when(mockUser.role).thenReturn("employer");

        activity.getScenario().onActivity(activity -> {
            activity.renderUI(mockPost);
        });

        onView(withId(R.id.complete_button))
                .check(matches(isDisplayed()));
        onView(withId(R.id.complete_button)).perform(click());
        verify(mockPost).updateCompletionStatus(any(), eq(mockPost.id.postId), eq(true));
    }
}
