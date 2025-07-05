package com.example.quickcash.utils.validation;

import com.example.quickcash.models.PostModel;

public class JobValidation {

    /**
     * Enum representing the job's display location on the dashboard.
     */
    public enum JobStatusView {
        ACTIVE_POSTING,   // For employers: job is not yet accepted
        ACTIVE_JOB,       // For both: job is accepted and ongoing
        COMPLETED_JOB,    // For both: job is completed
        HIDDEN            // Do not display (e.g., deleted)
    }

    /**
     * Returns the appropriate view location for a job posting, based on the job's status flags
     * and the current user's role (employee or employer).
     *
     * @param post        The job post model to validate.
     * @param isEmployer  True if the current user is an employer; false if employee.
     * @return            A JobStatusView enum indicating where to display this job.
     */
    public static JobStatusView getJobViewForUser(PostModel post, boolean isEmployer) {
        if (post.deleted) {
            return JobStatusView.HIDDEN;
        }

        if (!post.activated) {
            return isEmployer ? JobStatusView.ACTIVE_POSTING : JobStatusView.HIDDEN;
        }

        if (post.activated && !post.completed) {
            return JobStatusView.ACTIVE_JOB;
        }

        if (post.completed) {
            return JobStatusView.COMPLETED_JOB;
        }

        return JobStatusView.HIDDEN;
    }
}