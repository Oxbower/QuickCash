package com.example.quickcash.unittests;

import static com.example.quickcash.utils.constants.TestConstants.JobPost.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import com.example.quickcash.controllers.PostController;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.firebase.DatabaseRaw;
import com.example.quickcash.models.PostModel;

import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class JobCreationTests {
    private AuthManager mockAuthManager;

    private PostController postController;

    @Before
    public void setup() {
        mockAuthManager = mock(AuthManager.class);
        when(mockAuthManager.getUID()).thenReturn("12345678910");
        postController = new PostController(mockAuthManager);
    }

    @Test
    public void checkCorrectJobPostStructure() {
        String posterId = POSTER_ID;
        String title = TITLE;
        String address = ADDRESS;
        String duration = DURATION;
        String durationUnit = DURATION_UNIT;
        String urgency = URGENCY;
        String rate = RATE;
        String pay = PAY;
        String description = DESCRIPTION;
        String jobType = JOB_TYPE;
        String startDate = START_DATE;

        PostModel post = new PostModel();
        post.setAuthManager(mockAuthManager);
        post.setPostModel(TITLE, ADDRESS, DURATION, DURATION_UNIT, RATE, PAY, DESCRIPTION, JOB_TYPE, START_DATE, URGENCY);

        try(MockedStatic<DatabaseRaw> mockedStatic = Mockito.mockStatic(DatabaseRaw.class)) {
            mockedStatic.when(() ->
                    DatabaseRaw.writeDatabase(anyString(), any(), anyList(), any(PostModel.class))
            ).thenAnswer(i -> {
                FirebaseCallback<?> callback = i.getArgument(1);
                callback.onSuccess(new Response<>(true, null, ResponseTypes.SUCCESS));
                return null;
            });

            FirebaseCallback<PostModel> callback = new FirebaseCallback<PostModel>() {
                @Override
                public void onSuccess(Response<PostModel> response) {
                }

                @Override
                public void onError(Response<PostModel> response) {
                }
            };

            postController.createNewPost(callback, post);

            mockedStatic.verify(() -> DatabaseRaw.writeDatabase(anyString(), any(), anyList(), any()), times(2));
        }
    }
}
