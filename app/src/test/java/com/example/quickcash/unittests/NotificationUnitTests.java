package com.example.quickcash.unittests;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

import com.example.quickcash.controllers.NotificationController;
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.PreferenceModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.services.LocationServices;

import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.Collections;

public class NotificationUnitTests {
    private PostController postController;
    private AuthManager mockAuthManager;

    @Before
    public void setup() {
        mockAuthManager = mock(AuthManager.class);
        postController = new PostController(mockAuthManager);
    }

    @Test
    public void matchingPreference() {
        PostModel post = new PostModel();
        post.postId = "job001";
        post.title = "Babysitting";
        post.category = "Child Care";
        post.latitude = 45.0f;
        post.longitude = -75.0f;

        UserModel employee = new UserModel();
        String UID = employee.getUID();
        employee.name = "Alice";
        employee.latitude = 45.001f;
        employee.longitude = -75.001f;

        try (
                MockedStatic<UserController> userStatic = mockStatic(UserController.class);
                MockedStatic<LocationServices> locationStatic = mockStatic(LocationServices.class);
                MockedConstruction<PreferenceModel> prefMock = mockConstruction(PreferenceModel.class, (mockPref, context) -> {
                    when(mockPref.getAuthManager()).thenReturn(mockAuthManager);
                    doAnswer(invocation -> {
                        String userId = invocation.getArgument(0);
                        FirebaseCallback<PreferenceModel> callback = invocation.getArgument(1);
                        PreferenceModel pref = new PreferenceModel();
                        pref.preferredCategories = List.of("Child Care"); // match
                        callback.onSuccess(new Response<>(true, pref, ResponseTypes.SUCCESS));
                        return null;
                    }).when(mockPref).getPreferencesByUserId(anyString(), any());
                })
        ) {
            userStatic.when(() -> UserController.getAllEmployees(any())).thenAnswer(invocation -> {
                FirebaseCallback<List<UserModel>> callback = invocation.getArgument(0);
                callback.onSuccess(new Response<>(true, List.of(employee), ResponseTypes.SUCCESS));
                return null;
            });

            locationStatic.when(() -> LocationServices.calculateDistanceBetween(anyFloat(), anyFloat(), anyFloat(), anyFloat()))
                    .thenReturn(10.0f); // within range

            NotificationController mockNotifController = mock(NotificationController.class);
            PostController spyPostController = spy(postController);
            doReturn(mockNotifController).when(spyPostController).createNotificationController();

            spyPostController.jobPostMatchNotification(post);

            verify(mockNotifController, timeout(500)).notifyEmployeeAboutPost(post, employee);
            verify(mockNotifController, timeout(500)).notifyEmployerAboutRecommendation(post, employee);
        }
    }

    @Test
    public void notMatchedPreferences() {
        PostModel post = new PostModel();
        post.postId = "post456";
        post.title = "Dog Walking";
        post.category = "Pet Care";
        post.latitude = 30.0f;
        post.longitude = -40.0f;

        UserModel employee = new UserModel();
        employee.UID = "emp002";
        employee.name = "Non-Matching User";
        employee.latitude = 26.0f;
        employee.longitude = -39.0f;

        try (
                MockedStatic<UserController> userStatic = mockStatic(UserController.class);
                MockedStatic<LocationServices> locationStatic = mockStatic(LocationServices.class);
                MockedConstruction<PreferenceModel> prefMock = mockConstruction(PreferenceModel.class, (mockPref, context) -> {
                    when(mockPref.getAuthManager()).thenReturn(mockAuthManager);
                    doAnswer(invocation -> {
                        FirebaseCallback<PreferenceModel> callback = invocation.getArgument(1);
                        PreferenceModel pref = new PreferenceModel();
                        pref.preferredCategories = List.of("Cooking"); // mismatch
                        callback.onSuccess(new Response<>(true, pref, ResponseTypes.SUCCESS));
                        return null;
                    }).when(mockPref).getPreferencesByUserId(anyString(), any());
                })
        ) {
            userStatic.when(() -> UserController.getAllEmployees(any())).thenAnswer(invocation -> {
                FirebaseCallback<List<UserModel>> callback = invocation.getArgument(0);
                callback.onSuccess(new Response<>(true, List.of(employee), ResponseTypes.SUCCESS));
                return null;
            });

            locationStatic.when(() -> LocationServices.calculateDistanceBetween(anyFloat(), anyFloat(), anyFloat(), anyFloat()))
                    .thenReturn(10.0f);  // within range

            NotificationController mockNotifController = mock(NotificationController.class);
            PostController spyPostController = spy(postController);
            doReturn(mockNotifController).when(spyPostController).createNotificationController();

            spyPostController.jobPostMatchNotification(post);

            verify(mockNotifController, never()).notifyEmployeeAboutPost(any(), any());
            verify(mockNotifController, never()).notifyEmployerAboutRecommendation(any(), any());
        }
    }

    @Test
    public void noPreferences() {
        PostModel post = new PostModel();
        post.postId = "post123";
        post.title = "Snow Shoveling";
        post.category = "Outdoor";
        post.latitude = 55.0f;
        post.longitude = -60.0f;

        UserModel employee = new UserModel();
        employee.UID = "emp001";
        employee.name = "Test User";
        employee.latitude = 55.0f;
        employee.longitude = -75.0f;

        try (
                MockedStatic<UserController> userStatic = mockStatic(UserController.class);
                MockedStatic<LocationServices> locationStatic = mockStatic(LocationServices.class);
                MockedConstruction<PreferenceModel> prefMock = mockConstruction(PreferenceModel.class, (mockPref, context) -> {
                    when(mockPref.getAuthManager()).thenReturn(mockAuthManager);
                    doAnswer(invocation -> {
                        FirebaseCallback<PreferenceModel> callback = invocation.getArgument(1);
                        PreferenceModel pref = new PreferenceModel();
                        pref.preferredCategories = null; // no preferences
                        callback.onSuccess(new Response<>(true, pref, ResponseTypes.SUCCESS));
                        return null;
                    }).when(mockPref).getPreferencesByUserId(anyString(), any());
                })
        ) {
            userStatic.when(() -> UserController.getAllEmployees(any())).thenAnswer(invocation -> {
                FirebaseCallback<List<UserModel>> callback = invocation.getArgument(0);
                callback.onSuccess(new Response<>(true, List.of(employee), ResponseTypes.SUCCESS));
                return null;
            });

            locationStatic.when(() -> LocationServices.calculateDistanceBetween(anyFloat(), anyFloat(), anyFloat(), anyFloat()))
                    .thenReturn(10.0f);  // within range

            NotificationController mockNotifController = mock(NotificationController.class);
            PostController spyPostController = spy(postController);
            doReturn(mockNotifController).when(spyPostController).createNotificationController();

            spyPostController.jobPostMatchNotification(post);

            verify(mockNotifController, never()).notifyEmployeeAboutPost(any(), any());
            verify(mockNotifController, never()).notifyEmployerAboutRecommendation(any(), any());
        }
    }
}
