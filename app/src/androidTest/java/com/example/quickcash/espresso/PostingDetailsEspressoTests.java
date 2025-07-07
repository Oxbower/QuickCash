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

import android.content.Intent;
import android.util.Log;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import com.example.quickcash.R;
import com.example.quickcash.activities.PostingDetails;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;

import org.junit.Before;
import org.junit.Test;

public class PostingDetailsEspressoTests {

    private ActivityScenario<PostingDetails> activity;
    private PostModel mockPost;
    private UserModel fakeUser;

    @Before
    public void setup() throws Exception {
        try {
            Intent intent = new Intent(ApplicationProvider.getApplicationContext(), PostingDetails.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.putExtra("testMode", true);

            activity = ActivityScenario.launch(intent);
            mockPost = mock(PostModel.class);
            mockPost.id           = new PostModel().new UniqueID(TestConstants.JobPost.POSTER_ID, "abc123");
            mockPost.title        = TestConstants.JobPost.TITLE;
            mockPost.address      = TestConstants.JobPost.ADDRESS;
            mockPost.description  = TestConstants.JobPost.DESCRIPTION;
            mockPost.category     = TestConstants.JobPost.JOB_TYPE;
            mockPost.startDate    = TestConstants.JobPost.START_DATE;
            mockPost.urgency      = TestConstants.JobPost.URGENCY;
            mockPost.rate         = TestConstants.JobPost.RATE;
            mockPost.pay          = TestConstants.JobPost.PAY;
            mockPost.duration     = TestConstants.JobPost.DURATION;
            mockPost.durationUnit = TestConstants.JobPost.DURATION_UNIT;

            when(mockPost.isActivated()).thenReturn(true);
            when(mockPost.isCompleted()).thenReturn(false);


            doAnswer(invocation -> {
                FirebaseCallback<PostModel> cb = invocation.getArgument(0);
                cb.onSuccess(new Response<>(true, mockPost, ResponseTypes.SUCCESS));
                return null;
            }).when(mockPost).readDocument(any(FirebaseCallback.class), eq(PostModel.class));

            fakeUser = new UserModel();
            fakeUser.setUserModel(
                    TestConstants.ValidUser.EMAIL,
                    TestConstants.ValidUser.PASSWORD,
                    TestConstants.ValidUser.NAME,
                    TestConstants.ValidUser.PHONE_NUMBER,
                    TestConstants.ValidUser.ROLE_EMPLOYEE
            );

            activity.onActivity(act -> {
                act.setMockPostModel(mockPost);
                act.setMockUserModel(fakeUser);
            });

        } catch (Exception e) {
            Log.e(EnvironmentConstants.ESPRESSO_TAG, "Setup failed", e);
            throw new Exception("PostingDetails Espresso setup failed.", e);
        }
    }

    @Test
    public void testEmployeeSeesCompleteButton() {
        mockPost.completed = false;
        mockPost.activated = true;
        fakeUser.role = TestConstants.ValidUser.ROLE_EMPLOYEE;

        activity.onActivity(PostingDetails::renderUI);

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
        mockPost.completed = true;
        fakeUser.role = TestConstants.ValidUser.ROLE_EMPLOYEE;

        activity.onActivity(PostingDetails::renderUI);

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

        activity.onActivity(PostingDetails::renderUI);

        onView(withId(R.id.delete_button))
                .check(matches(isDisplayed()))
                .perform(click());

        verify(mockPost).updateDeletedStatus(
                any(FirebaseCallback.class),
                eq(mockPost.id.postId),
                eq(false)
        );
    }

    @Test
    public void testEmployerSeesCompleteButtonForActiveJob() {
        fakeUser.role = TestConstants.ValidUser.ROLE_EMPLOYER;
        when(mockPost.isActivated()).thenReturn(true);
        when(mockPost.isCompleted()).thenReturn(false);

        activity.onActivity(PostingDetails::renderUI);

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
