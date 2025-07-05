package com.example.quickcash.utils.validation;

import com.example.quickcash.models.PostModel;

public class PostingDetailsValidation {

    public enum PostingDetailAction {
        SHOW_COMPLETE_BUTTON,
        SHOW_DELETE_BUTTON,
        NO_ACTION
    }

    /**
     * Determine whether the "Complete" button should be shown.
     *
     * @param post The job to evaluate.
     * @param isEmployer True if user is employer.
     * @return True if "Complete" button should be shown.
     */
    public static boolean shouldShowCompleteButton(PostModel post, boolean isEmployer) {
        // Only show if job is activated and not yet completed
        return post.activated && !post.completed && !post.deleted;
    }

    /**
     * Determine whether the "Delete" button should be shown.
     *
     * @param post The job to evaluate.
     * @param isEmployer True if user is employer.
     * @return True if "Delete" button should be shown.
     */
    public static boolean shouldShowDeleteButton(PostModel post, boolean isEmployer) {
        // Employer can delete only if not yet accepted
        if (isEmployer && !post.activated && !post.deleted) {
            return true;
        }

        // Both can delete completed jobs
        if (post.completed && !post.deleted) {
            return true;
        }

        return false;
    }

    /**
     * Perform the "Complete" action on a job.
     *
     * @param post The job to modify.
     */
    public static void completeJob(PostModel post) {
        if (!post.deleted && post.activated && !post.completed) {
            post.completed = true;
        }
    }

    /**
     * Perform the "Delete" action on a job.
     *
     * @param post The job to modify.
     */
    public static void deleteJob(PostModel post) {
        if (!post.deleted) {
            post.deleted = true;
        }
    }
}
