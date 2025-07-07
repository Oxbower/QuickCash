package com.example.quickcash.unittests;

import static com.example.quickcash.utils.validation.JobValidation.JobStatusView.ACTIVE_JOB;
import static com.example.quickcash.utils.validation.JobValidation.JobStatusView.ACTIVE_POSTING;
import static com.example.quickcash.utils.validation.JobValidation.JobStatusView.COMPLETED_JOB;
import static com.example.quickcash.utils.validation.JobValidation.JobStatusView.HIDDEN;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

import com.example.quickcash.models.PostModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.activities.PostingDetails;
import com.example.quickcash.utils.validation.JobValidation;
import com.example.quickcash.utils.validation.PostingDetailsValidation;

import org.junit.Before;
import org.junit.Test;

public class PostingDetailsTest {

    private PostModel post;

    @Before
    public void setup() {
        post = new PostModel();
    }

    @Test
    public void testShouldShowCompleteButton() {
        // only when activated && not completed
        post.activated = false; post.completed = false;
        assertFalse(PostingDetailsValidation.shouldShowCompleteButton(post, false));
        post.activated = true; post.completed = false;
        assertTrue(PostingDetailsValidation.shouldShowCompleteButton(post, false));
        post.completed = true;
        assertFalse(PostingDetailsValidation.shouldShowCompleteButton(post, false));
    }

    @Test
    public void testShouldShowDeleteButton() {
        // always if completed
        post.completed = true; post.activated = true;
        assertTrue(PostingDetailsValidation.shouldShowDeleteButton(post, false));
        // employer can delete unaccepted
        post.completed = false; post.activated = false;
        assertTrue(PostingDetailsValidation.shouldShowDeleteButton(post, true));
        // employee cannot delete unaccepted
        assertFalse(PostingDetailsValidation.shouldShowDeleteButton(post, false));
        // employee cannot delete active job
        post.activated = true;
        assertFalse(PostingDetailsValidation.shouldShowDeleteButton(post, false));
    }

    @Test
    public void testGetJobViewForUser_deleted() {
        post.deleted = true;
        assertEquals(HIDDEN, JobValidation.getJobViewForUser(post, false));
        assertEquals(HIDDEN, JobValidation.getJobViewForUser(post, true));
    }

    @Test
    public void testGetJobViewForUser_notActivated() {
        post.deleted = false;
        post.activated = false;
        // employee sees nothing
        assertEquals(HIDDEN, JobValidation.getJobViewForUser(post, false));
        // employer sees active posting
        assertEquals(ACTIVE_POSTING, JobValidation.getJobViewForUser(post, true));
    }

    @Test
    public void testGetJobViewForUser_activeJob() {
        post.activated = true;
        post.completed = false;
        assertEquals(ACTIVE_JOB, JobValidation.getJobViewForUser(post, false));
        assertEquals(ACTIVE_JOB, JobValidation.getJobViewForUser(post, true));
    }

    @Test
    public void testGetJobViewForUser_completedJob() {
        post.deleted   = false;
        post.activated = true;
        post.completed = true;

        assertEquals(COMPLETED_JOB,
                JobValidation.getJobViewForUser(post,false));

        assertEquals(COMPLETED_JOB,
                JobValidation.getJobViewForUser(post,true));
    }

}
