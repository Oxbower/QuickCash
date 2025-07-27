package com.example.quickcash.unittests;

import static com.example.quickcash.utils.constants.TestConstants.JobPost.*;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import com.example.quickcash.controllers.PostController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.firebase.DatabaseRaw;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.utils.validation.UserValidation;

import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class JobCreationTests {
    private AuthManager mockAuthManager;
    private PostController postController;
    private UserModel mockUser;
    private UserValidation validator;

    private UserModel  havePaypalEmail ;
    private UserModel noPayPalEmail;
    private static final String email = TestConstants.ValidUser.EMAIL;
    private static final String paypalEmail = TestConstants.ValidUser.EMAIL;
    private static final String password = TestConstants.ValidUser.PASSWORD;
    private static final String name = TestConstants.ValidUser.NAME;
    private static final String phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
    private static final String employer = TestConstants.ValidUser.ROLE_EMPLOYER;

    @Before
    public void setup() {
        validator = new UserValidation();
        mockAuthManager = mock(AuthManager.class);
        when(mockAuthManager.getUID()).thenReturn(TestConstants.ValidUser.UID);
        postController = new PostController(mockAuthManager);

        mockUser = new UserModel();
        mockUser.name = TestConstants.ValidUser.NAME;

        havePaypalEmail = new UserModel();
        noPayPalEmail = new UserModel();

        havePaypalEmail.setUserModel(email, paypalEmail, password, name, phoneNumber, employer);
        noPayPalEmail.setUserModel(email, password, name, phoneNumber, employer);
    }

    @Test
    public void checkCorrectJobPostStructure() {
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

            mockedStatic.when(() ->
                DatabaseRaw.readDatabaseStaticSingleValue(anyString(), any(), any(), any())
            ).thenAnswer(i -> {
                FirebaseCallback<UserModel> callback = i.getArgument(1);
                callback.onSuccess(new Response<>(true, mockUser, ResponseTypes.SUCCESS));
                return null;
            });

            FirebaseCallback<PostModel> callback = new FirebaseCallback<PostModel>() {
                @Override
                public void onSuccess(Response<PostModel> response) {}

                @Override
                public void onError(Response<PostModel> response) {}
            };

            postController.createNewPost(callback, post);
            mockedStatic.verify(() -> DatabaseRaw.writeDatabase(anyString(), any(), anyList(), any()), times(2));
        }
    }

    @Test
    public void testPostJobButtonAvailable(){

        assertTrue(validator.notSetPaypal(noPayPalEmail));
        assertFalse(validator.notSetPaypal(havePaypalEmail));
    }
}
