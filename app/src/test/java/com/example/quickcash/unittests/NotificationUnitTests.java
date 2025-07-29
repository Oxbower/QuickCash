package com.example.quickcash.unittests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static java.util.Arrays.asList;

import com.example.quickcash.controllers.NotificationController;
import com.example.quickcash.controllers.PostController;
import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.NotificationModel;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.PreferenceModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.firebase.DatabaseRaw;

import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotificationUnitTests {
    public NotificationController notifController;
    public AuthManager mockAuthManager;
    public PostController postController;
    public UserController mockUserController;

    public UserModel relevantUser;
    public UserModel irrelevantUser;
    public PostModel relevantPost;
    public PostModel irrelevantPost;

    public List<UserModel> allEmployees;
    public List<PreferenceModel> allPreferences;
    public List<NotificationModel> employeeNotifications;
    public List<NotificationModel> unreadEmployeeNotifications;
    public List<NotificationModel> employerNotifications;
    public List<NotificationModel> unreadEmployerNotifications;
    public List<NotificationModel> emptyNotifications;

//    public void mockGetAllUserCallback (List<UserModel> employees) {
//        doAnswer(invoke -> {
//            FirebaseCallback<List<UserModel>> callback = invoke.getArgument(0);
//            callback.onSuccess(new Response<>(true, employees, ResponseTypes.SUCCESS));
//            return null;
//        }).when(mockUserController).getAllEmployees(any(FirebaseCallback.class));
//    }

//    public void mockGetAllUserPrefCallback (Map<String, List<PreferenceModel>> userPreferences) {
//        //preferences will have to be tested as well, need to see implementation first.
//        for (Map.Entry<String, List<PreferenceModel>> tuple : userPreferences.entrySet()) {
//            String userId = tuple.getKey();
//            List<PreferenceModel> prefList = tuple.getValue();
//
//            doAnswer(invoke -> {
//                FirebaseCallback<List<PreferenceModel>> callback = invoke.getArgument(1);
//                callback.onSuccess(new Response<>(true, prefList, ResponseTypes.SUCCESS));
//                return null;
//            }).when(mockPreferenceModel).getPreferencesByUserId(eq(userId), any(FirebaseCallback.class));
//        }
//    }

    @Before
    public void setup() {
        postController = new PostController(mockAuthManager);
        notifController = new NotificationController();

        //Store employee users and their preferences
        relevantUser = mock(UserModel.class);
        relevantUser.email = TestConstants.ValidUser.EMAIL;
        relevantUser.password = TestConstants.ValidUser.PASSWORD;
        relevantUser.name = TestConstants.User1.ACCOUNT_NAME;
        relevantUser.phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
        relevantUser.role = TestConstants.ValidUser.ROLE_EMPLOYEE;

//        relevantUserPref = mock(PreferenceModel.class);
//        relevantUserPref.preferredCategories = List.of(FieldConstants.JOB_CATEGORIES.TECHNOLOGY);

        irrelevantUser = mock(UserModel.class);
        irrelevantUser.email = TestConstants.ValidUser.EMAIL;
        irrelevantUser.password = TestConstants.ValidUser.PASSWORD;
        irrelevantUser.name = TestConstants.User3.ACCOUNT_NAME;
        irrelevantUser.phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
        irrelevantUser.role = TestConstants.ValidUser.ROLE_EMPLOYEE;

//        irrelevantUserPref = mock(PreferenceModel.class);
//        irrelevantUserPref.preferredCategories = List.of(FieldConstants.JOB_CATEGORIES.MANUAL_LABOUR);

        allEmployees = asList(relevantUser, irrelevantUser);
//        allPreferences = asList(relevantUserPref, irrelevantUserPref);

//        Map<String, List<PreferenceModel>> prefTuple = new HashMap<>();
//        prefTuple.put(relevantUser.id, relevantUserPref);
//        prefTuple.put(relevantUser.id, irrelevantUserPref);

        //Store posts
        relevantPost = mock(PostModel.class);
        relevantPost.id = new PostModel().new UniqueID(TestConstants.JobPost.POSTER_ID, "abc123");
        relevantPost.title = TestConstants.JobPost4.TITLE;
        relevantPost.address = TestConstants.JobPost4.ADDRESS;
        relevantPost.description = TestConstants.JobPost4.DESCRIPTION;
        relevantPost.category = TestConstants.JobPost4.JOB_TYPE;
        relevantPost.startDate = TestConstants.JobPost4.START_DATE;
        relevantPost.urgency = TestConstants.JobPost4.URGENCY;
        relevantPost.rate = TestConstants.JobPost4.RATE;
        relevantPost.pay = TestConstants.JobPost4.PAY;
        relevantPost.duration = TestConstants.JobPost4.DURATION;
        relevantPost.durationUnit = TestConstants.JobPost4.DURATION_UNIT;
        relevantPost.deleted = false;
        relevantPost.accepted = false;
        relevantPost.completed = false;

        irrelevantPost = mock(PostModel.class);
        irrelevantPost.id = new PostModel().new UniqueID(TestConstants.JobPost.POSTER_ID, "abc123");
        irrelevantPost.title = TestConstants.JobPost.TITLE;
        irrelevantPost.address = TestConstants.JobPost.ADDRESS;
        irrelevantPost.description = TestConstants.JobPost.DESCRIPTION;
        irrelevantPost.category = TestConstants.JobPost.JOB_TYPE;
        irrelevantPost.startDate = TestConstants.JobPost.START_DATE;
        irrelevantPost.urgency = TestConstants.JobPost.URGENCY;
        irrelevantPost.rate = TestConstants.JobPost.RATE;
        irrelevantPost.pay = TestConstants.JobPost.PAY;
        irrelevantPost.duration = TestConstants.JobPost.DURATION;
        irrelevantPost.durationUnit = TestConstants.JobPost.DURATION_UNIT;
        irrelevantPost.deleted = false;
        irrelevantPost.accepted = false;
        irrelevantPost.completed = false;

        //Notifications for the employee
        NotificationModel postNotif1 = mock(NotificationModel.class);
        postNotif1.notificationId = TestConstants.JobPost1.POST_ID;
        postNotif1.userId = TestConstants.User1.EMPLOYEE_ID;
        postNotif1.postId = TestConstants.JobPost1.POST_ID;
        postNotif1.postTitle = TestConstants.JobPost1.TITLE;
        postNotif1.posterName = TestConstants.JobPost1.POSTER_NAME; //need this, add it in please!
        postNotif1.duration = TestConstants.JobPost1.DURATION + " " + TestConstants.JobPost1.DURATION_UNIT;
        postNotif1.payRate = TestConstants.JobPost1.PAY;
        postNotif1.postCategory = TestConstants.JobPost1.JOB_TYPE;
        postNotif1.urgency = TestConstants.JobPost1.URGENCY; //need this, add it in please!
        postNotif1.read = false;

        NotificationModel postNotif2 = mock(NotificationModel.class);
        postNotif2.notificationId = TestConstants.JobPost4.POST_ID;
        postNotif2.userId = TestConstants.User1.EMPLOYEE_ID;
        postNotif2.postId = TestConstants.JobPost4.POST_ID;
        postNotif2.postTitle = TestConstants.JobPost4.TITLE;
        postNotif2.posterName = TestConstants.JobPost4.POSTER_NAME;
        postNotif2.duration = TestConstants.JobPost4.DURATION + " " + TestConstants.JobPost4.DURATION_UNIT;
        postNotif2.payRate = TestConstants.JobPost4.PAY;
        postNotif2.postCategory = TestConstants.JobPost4.JOB_TYPE;
        postNotif2.urgency = TestConstants.JobPost4.URGENCY;
        postNotif2.read = false;

        NotificationModel postNotif3 = mock(NotificationModel.class);
        postNotif3.notificationId = TestConstants.JobPost1.POST_ID;
        postNotif3.userId = TestConstants.User1.EMPLOYEE_ID;
        postNotif3.postId = TestConstants.JobPost3.POST_ID;
        postNotif3.postTitle = TestConstants.JobPost3.TITLE;
        postNotif3.posterName = TestConstants.JobPost3.POSTER_NAME;
        postNotif3.duration = TestConstants.JobPost3.DURATION + " " + TestConstants.JobPost3.DURATION_UNIT;
        postNotif3.payRate = TestConstants.JobPost3.PAY;
        postNotif3.postCategory = TestConstants.JobPost3.JOB_TYPE;
        postNotif3.urgency = TestConstants.JobPost3.URGENCY;
        postNotif3.read = true;

        employeeNotifications = asList(postNotif1, postNotif2, postNotif3);
        unreadEmployeeNotifications = asList(postNotif1, postNotif2);

        //Notifications for the employer
        NotificationModel employeeNotif1 = mock(NotificationModel.class);
        employeeNotif1.notificationId = TestConstants.JobPost3.POST_ID + TestConstants.User1.EMPLOYEE_ID;
        employeeNotif1.userId = TestConstants.JobPost3.POSTER_ID;
        employeeNotif1.postId = TestConstants.JobPost3.POST_ID;
        employeeNotif1.postTitle = TestConstants.JobPost3.TITLE;
        employeeNotif1.postCategory = TestConstants.JobPost3.JOB_TYPE;
        employeeNotif1.matchedUserId = TestConstants.User1.EMPLOYEE_ID;
        employeeNotif1.matchedUserName = TestConstants.User1.ACCOUNT_NAME;
        employeeNotif1.rating = TestConstants.User1.USER_RATING; //we want to show the recommended employees rating in the notifs!
        employeeNotif1.read = false;

        NotificationModel employeeNotif2 = mock(NotificationModel.class);
        employeeNotif2.notificationId = TestConstants.JobPost3.POST_ID + TestConstants.User2.EMPLOYEE_ID;
        employeeNotif2.userId = TestConstants.JobPost3.POSTER_ID;
        employeeNotif2.postId = TestConstants.JobPost3.POST_ID;
        employeeNotif2.postTitle = TestConstants.JobPost3.TITLE;
        employeeNotif2.postCategory = TestConstants.JobPost3.JOB_TYPE;
        employeeNotif2.matchedUserId = TestConstants.User2.EMPLOYEE_ID;
        employeeNotif2.matchedUserName = TestConstants.User2.ACCOUNT_NAME;
        employeeNotif2.rating = TestConstants.User2.USER_RATING; //we want to show the recommended employees rating in the notifs!
        employeeNotif2.read = false;

        NotificationModel employeeNotif3 = mock(NotificationModel.class);
        employeeNotif3.notificationId = TestConstants.JobPost3.POST_ID + TestConstants.User3.EMPLOYEE_ID;
        employeeNotif3.userId = TestConstants.JobPost3.POSTER_ID;
        employeeNotif3.postId = TestConstants.JobPost3.POST_ID;
        employeeNotif3.postTitle = TestConstants.JobPost3.TITLE;
        employeeNotif3.postCategory = TestConstants.JobPost3.JOB_TYPE;
        employeeNotif3.matchedUserId = TestConstants.User3.EMPLOYEE_ID;
        employeeNotif3.matchedUserName = TestConstants.User3.ACCOUNT_NAME;
        employeeNotif3.rating = TestConstants.User3.USER_RATING; //we want to show the recommended employees rating in the notifs!
        employeeNotif3.read = true;

        employerNotifications = asList(employeeNotif1, employeeNotif2, employeeNotif3);
        unreadEmployerNotifications = asList(employeeNotif1, employeeNotif2);
        emptyNotifications = new ArrayList<>();

//        mockGetAllUserCallback(allEmployees);
//        mockGetAllUserPrefCallback(prefTuple);
    }

//    @Test
//    public void ifUnreadEmployeeNotifications() {
//        //lets split this up to a public facing function and a backend facing one, so its easier to test
//        //and not a mock callback hell.
//        assertEquals(unreadEmployeeNotifications, notifController.filterByRead(employeeNotifications));
//    }
//
//    @Test
//    public void ifUnreadEmployerNotifications() {
//        //lets split this up to a public facing function and a backend facing one, so its easier to test
//        //and not a mock callback hell.
//        assertEquals(unreadEmployerNotifications, notifController.filterByRead(employerNotifications));
//    }
//
//    @Test
//    public void ifNotificationIsRead () {
//        notifController.notificationModel = employeeNotifications.get(1);
//
//        try(MockedStatic<DatabaseRaw> mockedStatic = Mockito.mockStatic(DatabaseRaw.class)) {
//            mockedStatic.when(() ->
//                    DatabaseRaw.updateField(anyString(), any(FirebaseCallback.class), anyList(), any(Map.class))
//            ).thenAnswer(i -> {
//                FirebaseCallback<?> callback = i.getArgument(1);
//                callback.onSuccess(new Response<>(true, null, ResponseTypes.SUCCESS));
//                return null;
//            });
//
//            notifController.markNotificationAsRead(relevantUser.id, postNotif2.notificationId);
//            mockedStatic.verify(() -> DatabaseRaw.updateField(anyString(), any(FirebaseCallback.class), anyList(), any(Map.class)), times(2));
//        }
//    }
    @Test
    public void checkIfPostMatchUserPref () {
        try(MockedStatic<UserController> mockedStatic = Mockito.mockStatic(UserController.class)) {
            mockedStatic.when(() ->
                    UserController.getAllEmployees(any(FirebaseCallback.class))
            ).thenAnswer(i -> {
                FirebaseCallback<List<UserModel>> callback = i.getArgument(1);
                callback.onSuccess(new Response<>(true, allEmployees, ResponseTypes.SUCCESS));
                return null;
            });

            postController.jobPostMatchNotification(relevantPost);
//            mockedStatic.verify(() -> DatabaseRaw.updateField(any(FirebaseCallback.class)), times(2));
        }
    }

    @Test
    public void checkIfNotificationBuilt () {
        NotificationModel employeeNotification = notifController.buildNotification(relevantPost, relevantUser, false);
        NotificationModel employerNotification = notifController.buildNotification(relevantPost, relevantUser, true);

        assertEquals(employeeNotification.notificationId, relevantPost.postId);
        assertEquals(employerNotification.notificationId, (relevantPost.postId + "null"));
    }

    @Test
    public void checkIfNotifyEmployeeWorks () {
        NotificationModel fakeNotification = employeeNotifications.get(1);
        notifController.pushNotificationAboutPost(fakeNotification);
        verify(fakeNotification).writeDocument(any(FirebaseCallback.class));
    }

    @Test
    public void checkIfNotifyEmployerWorks () {
        NotificationModel fakeNotification = employerNotifications.get(1);
        notifController.pushNotificationAboutPost(fakeNotification);
        verify(fakeNotification).writeDocument(any(FirebaseCallback.class));
    }
}
