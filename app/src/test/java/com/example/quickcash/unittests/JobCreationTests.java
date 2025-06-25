package com.example.quickcash.unittests;


import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

import com.example.quickcash.controllers.PostingController;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.example.quickcash.models.PostModel;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

public class JobCreationTests {
    @Mock
    FirebaseDatabase mockDatabase;
    @Mock
    DatabaseReference mockDbRef;
    @Mock
    DatabaseReference mockCreatedPostRef;
    
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        when(mockDatabase.getReference("posts")).thenReturn(mockDbRef);
        when(mockDbRef.push()).thenReturn(mockCreatedPostRef);
    }

    @Test
    public void checkCorrectJobPostStructure() {
        String posterId = "fake123";
        String title = "test creating job post";
        String address = "419 Parkland Drive";
        String duration = "5 hours";
        String pay = "16";
        String description = "fake job description";
        String jobType = "Technology";

        PostModel post = new PostModel();
        post.setPostModel(posterId, title, address, duration, pay, description, jobType);

        PostingController.createPost(mockDatabase, post);
        ArgumentCaptor<PostModel> captor = ArgumentCaptor.forClass(PostModel.class);
        Mockito.verify(mockCreatedPostRef).setValue(captor.capture());

        PostModel actualPost = captor.getValue();

        assertEquals(posterId, actualPost.posterId);
        assertEquals(title, actualPost.title);
        assertEquals(address, actualPost.address);
        assertEquals(duration, actualPost.duration);
        assertEquals(pay, actualPost.pay);
        assertEquals(description, actualPost.description);
        assertEquals(jobType, actualPost.jobType);
    }
}
