package com.example.quickcash.unittests;

import static org.junit.Assert.assertEquals;
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.DatabaseRaw;
import com.example.quickcash.models.PostModel;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

public class JobCreationTests {
    @Mock
    FirebaseCallback<Void> mockCallback;

    private PostController postController;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        postController = new PostController();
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
        String startDate = "2025-06-25";

        PostModel post = new PostModel();
        post.setPostModel(posterId, title, address, duration, pay, description, jobType, startDate);

        try(MockedStatic<DatabaseRaw> mockedStatic = Mockito.mockStatic(DatabaseRaw.class)) {
            PostModel[] capturedPost = new PostModel[1];

            mockedStatic.when(() ->
                    DatabaseRaw.writeDatabase(Mockito.eq("posts"), Mockito.anyList(), Mockito.any(PostModel.class))
            ).thenAnswer(i -> {
                capturedPost[0] = i.getArgument(2);
                mockCallback.onSuccess(new Response<>(true, null, ResponseTypes.SUCCESS));
                return null;
            });

            postController.createNewPost(mockCallback, post);
            PostModel actualPost = capturedPost[0];

            assertEquals(posterId, actualPost.posterId);
            assertEquals(title, actualPost.title);
            assertEquals(address, actualPost.address);
            assertEquals(duration, actualPost.duration);
            assertEquals(pay, actualPost.pay);
            assertEquals(description, actualPost.description);
            assertEquals(jobType, actualPost.jobType);
            assertEquals(startDate, actualPost.startDate);
        }
    }
}
