package com.example.quickcash.unittests;

import static com.example.quickcash.utils.constants.TestConstants.JobPost.ADDRESS;
import static com.example.quickcash.utils.constants.TestConstants.JobPost.DESCRIPTION;
import static com.example.quickcash.utils.constants.TestConstants.JobPost.DURATION;
import static com.example.quickcash.utils.constants.TestConstants.JobPost.DURATION_UNIT;
import static com.example.quickcash.utils.constants.TestConstants.JobPost.JOB_TYPE;
import static com.example.quickcash.utils.constants.TestConstants.JobPost.PAY;
import static com.example.quickcash.utils.constants.TestConstants.JobPost.RATE;
import static com.example.quickcash.utils.constants.TestConstants.JobPost.START_DATE;
import static com.example.quickcash.utils.constants.TestConstants.JobPost.TITLE;
import static com.example.quickcash.utils.constants.TestConstants.JobPost.URGENCY;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import com.example.quickcash.controllers.PostController;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.firebase.DatabaseRaw;

import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class JobCreationTests {
    private AuthManager mockAuthManager;
    private PostController postController;
    private UserModel mockUser;

    @Before
    public void setup() {
        mockAuthManager = mock(AuthManager.class);
        when(mockAuthManager.getUID()).thenReturn(TestConstants.ValidUser.UID);
        postController = new PostController(mockAuthManager);

        mockUser = new UserModel();
        mockUser.name = TestConstants.ValidUser.NAME;
    }

    @Test
    public void checkCorrectJobPostStructure() {
        PostModel post = new PostModel();
        post.setAuthManager(mockAuthManager);
        post.setPostModel(TITLE, ADDRESS, DURATION, DURATION_UNIT, RATE, PAY, DESCRIPTION, JOB_TYPE, START_DATE, URGENCY);

        try (MockedStatic<DatabaseRaw> mockedStatic = Mockito.mockStatic(DatabaseRaw.class)) {
            mockedStatic.when(() ->
                    DatabaseRaw.writeDatabase(anyString(), any(), anyList(), any(PostModel.class))
            ).thenAnswer(i -> {
                FirebaseCallback<?> callback = i.getArgument(1);
                callback.onSuccess(new Response<>(true, null, ResponseTypes.SUCCESS));
                return null;
            });

            mockedStatic.when(() ->
                    DatabaseRaw.readDatabaseStaticSingleValue(anyString(), any(), any(), any())
            ).thenAnswer(i -> {
                FirebaseCallback<UserModel> callback = i.getArgument(1);
                callback.onSuccess(new Response<>(true, mockUser, ResponseTypes.SUCCESS));
                return null;
            });

            FirebaseCallback<PostModel> callback = new FirebaseCallback<>() {
                @Override
                public void onSuccess(Response<PostModel> response) {}

                @Override
                public void onError(Response<PostModel> response) {}
            };

            postController.createNewPost(callback, post);
            mockedStatic.verify(() -> DatabaseRaw.writeDatabase(anyString(), any(), anyList(), any()), times(2));
        }
    }
}
