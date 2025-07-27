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

import java.lang.reflect.Field;
import java.util.List;
import java.util.Collections;

public class NotificationUnitTests {
    private PostController postController;
    private NotificationController mockNotifController;
    private PreferenceModel spyPref;
    private PostModel post;
    private UserModel employee;
    private String employeeUID;

    @Before
    public void setup() {
        postController = new PostController(null);
        mockNotifController = mock(NotificationController.class);
        Field notifField = PostController.class.getDeclaredField("notificationController");
        notifField.setAccessible(true);
        notifField.set(postController, mockNotifController);

        //constant test employee
        employee = new UserModel();
        employeeUID = "testUID";
        employee.name = "Test Employee";
        employee.latitude = 45.001f;
        employee.longitude = -75.001f;

        //constant test job post
        post = new PostModel();
        post.postId = "post001";
        post.title = "Test Job";
        post.category = "Child Care";
        post.latitude = 45.0f;
        post.longitude = -75.0f;
    }

    @Test
    public void matchingPreference() throws Exception{
        try (
                MockedStatic<UserController> userStatic = mockStatic(UserController.class);
                MockedStatic<LocationServices> locationStatic = mockStatic(LocationServices.class)
        ) {
            userStatic.when(() -> UserController.getAllEmployees(any())).thenAnswer(invocation -> {
                FirebaseCallback<List<UserModel>> callback = invocation.getArgument(0);
                callback.onSuccess(new Response<>(true, List.of(employee), ResponseTypes.SUCCESS));
                return null;
            });

            locationStatic.when(() -> LocationServices.calculateDistanceBetween(anyFloat(), anyFloat(), anyFloat(), anyFloat()))
                    .thenReturn(10.0f); //within range

            PreferenceModel mockPref = mock(PreferenceModel.class);
            mockPref.preferredCategories = List.of("Child Care"); //matching preference

            spyPref = spy(new PreferenceModel());
            doAnswer(invocation -> {
                FirebaseCallback<PreferenceModel> callback = invocation.getArgument(1);
                callback.onSuccess(new Response<>(true, mockPref, ResponseTypes.SUCCESS));
                return null;
            }).when(spyPref).getPreferencesByUserId(eq(employeeUID), any());

            Field prefField = PostController.class.getDeclaredField("preferenceModel");
            prefField.setAccessible(true);
            prefField.set(postController, spyPref);

            postController.jobPostMatchNotification(post);

            verify(mockNotifController, timeout(500)).notifyEmployeeAboutPost(post, employee);
            verify(mockNotifController, timeout(500)).notifyEmployerAboutRecommendation(post, employee);
        }
    }

    @Test
    public void notMatchedPreferences() throws Exception{
        try (
                MockedStatic<UserController> userStatic = mockStatic(UserController.class);
                MockedStatic<LocationServices> locationStatic = mockStatic(LocationServices.class)
        ) {
            userStatic.when(() -> UserController.getAllEmployees(any())).thenAnswer(invocation -> {
                FirebaseCallback<List<UserModel>> callback = invocation.getArgument(0);
                callback.onSuccess(new Response<>(true, List.of(employee), ResponseTypes.SUCCESS));
                return null;
            });

            locationStatic.when(() -> LocationServices.calculateDistanceBetween(anyFloat(), anyFloat(), anyFloat(), anyFloat()))
                    .thenReturn(10.0f);

            PreferenceModel mockPref = mock(PreferenceModel.class);
            mockPref.preferredCategories = List.of("Cooking"); //mismatch

            spyPref = spy(new PreferenceModel());
            doAnswer(invocation -> {
                FirebaseCallback<PreferenceModel> callback = invocation.getArgument(1);
                callback.onSuccess(new Response<>(true, mockPref, ResponseTypes.SUCCESS));
                return null;
            }).when(spyPref).getPreferencesByUserId(eq(employeeUID), any());

            Field prefField = PostController.class.getDeclaredField("preferenceModel");
            prefField.setAccessible(true);
            prefField.set(postController, spyPref);

            postController.jobPostMatchNotification(post);

            verify(mockNotifController, never()).notifyEmployeeAboutPost(any(), any());
            verify(mockNotifController, never()).notifyEmployerAboutRecommendation(any(), any());
        }
    }

    @Test
    public void noPreferences() throws Exception{
        try (
                MockedStatic<UserController> userStatic = mockStatic(UserController.class);
                MockedStatic<LocationServices> locationStatic = mockStatic(LocationServices.class)
        ) {
            userStatic.when(() -> UserController.getAllEmployees(any())).thenAnswer(invocation -> {
                FirebaseCallback<List<UserModel>> callback = invocation.getArgument(0);
                callback.onSuccess(new Response<>(true, List.of(employee), ResponseTypes.SUCCESS));
                return null;
            });

            locationStatic.when(() -> LocationServices.calculateDistanceBetween(anyFloat(), anyFloat(), anyFloat(), anyFloat()))
                    .thenReturn(10.0f);

            PreferenceModel mockPref = mock(PreferenceModel.class);
            mockPref.preferredCategories = null; //no preferences

            spyPref = spy(new PreferenceModel());
            doAnswer(invocation -> {
                FirebaseCallback<PreferenceModel> callback = invocation.getArgument(1);
                callback.onSuccess(new Response<>(true, mockPref, ResponseTypes.SUCCESS));
                return null;
            }).when(spyPref).getPreferencesByUserId(eq(employeeUID), any());

            Field prefField = PostController.class.getDeclaredField("preferenceModel");
            prefField.setAccessible(true);
            prefField.set(postController, spyPref);

            postController.jobPostMatchNotification(post);

            verify(mockNotifController, never()).notifyEmployeeAboutPost(any(), any());
            verify(mockNotifController, never()).notifyEmployerAboutRecommendation(any(), any());
        }
    }
}
