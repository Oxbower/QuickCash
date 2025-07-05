package com.example.quickcash.unittests;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

import android.widget.LinearLayout;

import com.example.quickcash.models.PostModel;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.validation.JobValidation;
import com.example.quickcash.utils.validation.JobValidation.JobStatusView;

import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

public class DashboardJobsLoadTest {

    private LinearLayout activeJobs;
    private LinearLayout completedJobs;
    private LinearLayout activePostings;

    private List<PostModel> posts;

    @Before
    public void setup() {
        activeJobs = mock(LinearLayout.class);
        completedJobs = mock(LinearLayout.class);
        activePostings = mock(LinearLayout.class);

        posts = new ArrayList<>();

        // Mock posts with different states
        PostModel post1 = new PostModel(); // Unaccepted post
        post1.deleted = false;
        post1.activated = false;
        post1.completed = false;

        PostModel post2 = new PostModel(); // Accepted, not completed
        post2.deleted = false;
        post2.activated = true;
        post2.completed = false;

        PostModel post3 = new PostModel(); // Accepted and completed
        post3.deleted = false;
        post3.activated = true;
        post3.completed = true;

        PostModel post4 = new PostModel(); // Deleted post
        post4.deleted = true;

        posts.add(post1);
        posts.add(post2);
        posts.add(post3);
        posts.add(post4);
    }

    @Test
    public void testEmployeeJobDistribution() {
        int activeJobCount = 0;
        int completedJobCount = 0;

        for (PostModel post : posts) {
            JobStatusView view = JobValidation.getJobViewForUser(post, false);
            switch (view) {
                case ACTIVE_JOB:
                    activeJobCount++;
                    break;
                case COMPLETED_JOB:
                    completedJobCount++;
                    break;
                case HIDDEN:
                case ACTIVE_POSTING:
                default:
                    break;
            }
        }

        assertEquals(1, activeJobCount);     // Only post2
        assertEquals(1, completedJobCount); // Only post3
    }

    @Test
    public void testEmployerJobDistribution() {
        int activeJobCount = 0;
        int completedJobCount = 0;
        int activePostingCount = 0;

        for (PostModel post : posts) {
            JobStatusView view = JobValidation.getJobViewForUser(post, true);
            switch (view) {
                case ACTIVE_JOB:
                    activeJobCount++;
                    break;
                case COMPLETED_JOB:
                    completedJobCount++;
                    break;
                case ACTIVE_POSTING:
                    activePostingCount++;
                    break;
                case HIDDEN:
                default:
                    break;
            }
        }

        assertEquals(1, activePostingCount); // Only post1
        assertEquals(1, activeJobCount);     // Only post2
        assertEquals(1, completedJobCount);  // Only post3
    }
}