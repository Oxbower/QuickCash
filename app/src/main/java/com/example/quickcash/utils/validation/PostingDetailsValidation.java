package com.example.quickcash.utils.validation;

import com.example.quickcash.models.PostModel;

public class PostingDetailsValidation {
    public boolean showAcceptButton(PostModel post, boolean isEmployer) {
        return !isEmployer && !post.accepted && !post.completed;
    }

    public boolean showDeleteButton(PostModel post, boolean isEmployer) {
        return isEmployer && !post.accepted && !post.completed;
    }

    public boolean showCompleteButton(PostModel post, boolean isEmployer) {
        return isEmployer && post.accepted && !post.completed;
    }
}
