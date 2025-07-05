package com.example.quickcash.unittests;

import static org.mockito.Mockito.*;

import com.example.quickcash.models.PostModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.activities.PostingDetails;

import org.junit.Before;
import org.junit.Test;

public class PostingDetailsTest {

    private PostModel mockPost;
    private PostingDetails postingDetail;

    @Before
    public void setup() {
        mockPost = mock(PostModel.class);
        postingDetail = new PostingDetails();

        postingDetail.setCurrentPost(mockPost);
    }

    @Test
    public void employeeCompletesActiveJob_shouldSetCompletedTrue() {

        postingDetail.setRoleIsEmployer(false); // employee
        when(mockPost.isActivated()).thenReturn(true);
        when(mockPost.isCompleted()).thenReturn(false);

        postingDetail.handleCompletePressed();


        verify(mockPost).updateCompletionStatus(any(FirebaseCallback.class), anyString(), eq(true));
    }

    @Test
    public void employeeDeletesCompletedJob_shouldSetDeletedTrue() {
        postingDetail.setRoleIsEmployer(false); // employee
        when(mockPost.isCompleted()).thenReturn(true);

        postingDetail.handleDeletePressed();

        verify(mockPost).updateDeletedStatus(any(FirebaseCallback.class), anyString(), eq(true));
    }

    @Test
    public void employerDeletesActivePosting_shouldSetDeletedTrue() {
        postingDetail.setRoleIsEmployer(true); // employer
        when(mockPost.isActivated()).thenReturn(false);
        when(mockPost.isCompleted()).thenReturn(false);

        postingDetail.handleDeletePressed();

        verify(mockPost).updateDeletedStatus(any(FirebaseCallback.class), anyString(), eq(true));
    }

    @Test
    public void employerCompletesActiveJob_shouldSetCompletedTrue() {
        postingDetail.setRoleIsEmployer(true); // employer
        when(mockPost.isActivated()).thenReturn(true);
        when(mockPost.isCompleted()).thenReturn(false);

        postingDetail.handleCompletePressed();

        verify(mockPost).updateCompletionStatus(any(FirebaseCallback.class), anyString(), eq(true));
    }
}
