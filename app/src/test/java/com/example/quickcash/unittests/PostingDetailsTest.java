package com.example.quickcash.unittests;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.quickcash.models.PostModel;
import com.example.quickcash.utils.validation.PostingDetailsValidation;

import org.junit.Before;
import org.junit.Test;

public class PostingDetailsTest {
    private PostModel post;
    private PostingDetailsValidation validator;

    @Before
    public void setup() {
        post = new PostModel();
        validator = new PostingDetailsValidation();
    }

    @Test
    public void testShouldShowAcceptButton() {
        post.accepted = false; post.completed = false;
        assertTrue(validator.showAcceptButton(post, false));
    }

    @Test
    public void testShouldShowDeleteButton() {
        // always if completed
        post.completed = false; post.accepted = false;
        assertTrue(validator.showDeleteButton(post, true));
    }

    @Test
    public void testShouldNotShowDeleteButton() {
        // always if completed
        post.completed = false; post.accepted = false;
        assertFalse(validator.showDeleteButton(post, false));

        post.completed = false; post.accepted = true;
        assertFalse(validator.showDeleteButton(post, true));

        post.completed = true; post.accepted = true;
        assertFalse(validator.showDeleteButton(post, true));
    }

    @Test
    public void testShouldNotShowAcceptButton() {
        // always if completed
        post.completed = false; post.accepted = false;
        assertFalse(validator.showAcceptButton(post, true));

        post.completed = false; post.accepted = true;
        assertFalse(validator.showAcceptButton(post, false));

        post.completed = true; post.accepted = true;
        assertFalse(validator.showAcceptButton(post, false));
    }
}
