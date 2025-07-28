package com.example.quickcash.unittests;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static java.util.Arrays.asList;

import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.constants.TestConstants;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class NotificationUnitTests {
    public NotificationController mockController;

    public UserModel fakeEmployee;
    public UserModel fakeEmployer;
    public UserModel relevantUser;
    public UserModel irrelevantUser;
    public PostModel relevantPost;
    public PostModel irrelevantPost;

    public List<NotificationModel> storedPosts;
    public List<NotificationModel> employeeNotifications;
    public List<NotificationModel> storedUsers;
    public List<NotificationModel> employerNotifications;
    public List<NotificationModel> emptyNotifications;

    @Before
    public void setup() {
        mockController = new NotificationController(null);

        fakeEmployee = new UserModel();
        fakeEmployee.id = TestConstants.ValidUser.UID;
        fakeEmployee.email = TestConstants.ValidUser.EMAIL;
        fakeEmployee.password = TestConstants.ValidUser.PASSWORD;
        fakeEmployee.name = TestConstants.ValidUser.NAME;
        fakeEmployee.phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
        fakeEmployee.role = TestConstants.ValidUser.ROLE_EMPLOYEE;
        fakeEmployee.favouriteJobTypes = List.of(FieldConstants.JOB_CATEGORIES.BABYSITTING);
        fakeEmployee.favouriteUsers = asList(TestConstants.JobPost1.POSTER_ID, TestConstants.JobPost4.POSTER_ID);

        fakeEmployer = new UserModel();
        fakeEmployee.id = TestConstants.ValidUser.UID;
        fakeEmployer.email = TestConstants.ValidUser.EMAIL;
        fakeEmployer.password = TestConstants.ValidUser.PASSWORD;
        fakeEmployer.name = TestConstants.ValidUser.NAME;
        fakeEmployer.phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
        fakeEmployer.role = TestConstants.ValidUser.ROLE_EMPLOYER;
        fakeEmployer.favouriteUsers = asList(TestConstants.User1.EMPLOYEE_ID, TestConstants.User3.EMPLOYEE_ID);

        relevantUser = mock(UserModel.class);
        relevantUser.id = TestConstants.User1.EMPLOYEE_ID;
        relevantUser.email = TestConstants.ValidUser.EMAIL;
        relevantUser.password = TestConstants.ValidUser.PASSWORD;
        relevantUser.name = TestConstants.User1.ACCOUNT_NAME;
        relevantUser.phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
        relevantUser.role = TestConstants.ValidUser.ROLE_EMPLOYEE;
        relevantUser.favouriteJobTypes = List.of(FieldConstants.JOB_CATEGORIES.TECHNOLOGY);

        irrelevantUser = mock(UserModel.class);
        irrelevantUser.id = TestConstants.User3.EMPLOYEE_ID;
        irrelevantUser.email = TestConstants.ValidUser.EMAIL;
        irrelevantUser.password = TestConstants.ValidUser.PASSWORD;
        irrelevantUser.name = TestConstants.User3.ACCOUNT_NAME;
        irrelevantUser.phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
        irrelevantUser.role = TestConstants.ValidUser.ROLE_EMPLOYEE;
        irrelevantUser.favouriteJobTypes = List.of(FieldConstants.JOB_CATEGORIES.MANUAL_LABOUR);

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

        NotificationModel post1 = mock(NotificationModel.class);
        post1.id = TestConstants.JobPost1.POST_ID;
        post1.title = TestConstants.JobPost1.TITLE;
        post1.posterName = TestConstants.JobPost1.POSTER_NAME;
        post1.duration = TestConstants.JobPost1.DURATION + " " + TestConstants.JobPost1.DURATION_UNIT;
        post1.pay = TestConstants.JobPost1.PAY;
        post1.jobType = TestConstants.JobPost1.JOB_TYPE;
        post1.startDate = TestConstants.JobPost1.START_DATE;
        post1.urgency = TestConstants.JobPost1.URGENCY;
        post1.read = false;

        NotificationModel post2 = mock(NotificationModel.class);
        post2.id = TestConstants.JobPost2.POST_ID;
        post2.title = TestConstants.JobPost2.TITLE;
        post2.posterName = TestConstants.JobPost2.POSTER_NAME;
        post2.duration = TestConstants.JobPost2.DURATION + " " + TestConstants.JobPost2.DURATION_UNIT;
        post2.pay = TestConstants.JobPost2.PAY;
        post2.jobType = TestConstants.JobPost2.JOB_TYPE;
        post2.startDate = TestConstants.JobPost2.START_DATE;
        post2.urgency = TestConstants.JobPost2.URGENCY;
        post2.read = true;

        NotificationModel post3 = mock(NotificationModel.class);
        post3.id = TestConstants.JobPost3.POST_ID;
        post3.title = TestConstants.JobPost3.TITLE;
        post3.posterName = TestConstants.JobPost3.POSTER_NAME;
        post3.duration = TestConstants.JobPost3.DURATION + " " + TestConstants.JobPost3.DURATION_UNIT;
        post3.pay = TestConstants.JobPost3.PAY;
        post3.jobType = TestConstants.JobPost3.JOB_TYPE;
        post3.startDate = TestConstants.JobPost3.START_DATE;
        post3.urgency = TestConstants.JobPost3.URGENCY;
        post3.read = false;

        storedPosts = asList(post1, post2, post3);
        employeeNotifications = asList(post1, post3);

        NotificationModel user1 = new NotificationModel();
        user1.setEmployerNotificationModel(
                TestCosntants.User1.EMPLOYEE_ID,
                TestConstants.User1.ACCOUNT_NAME,
                TestConstants.User1.JOB_TITLE,
                TestConstants.User1.USER_RATING,
                false);

        NotificationModel user2 = new NotificationModel();
        user1.setEmployerNotificationModel(
                TestCosntants.User2.EMPLOYEE_ID,
                TestConstants.User2.ACCOUNT_NAME,
                TestConstants.User2.JOB_TITLE,
                TestConstants.User2.USER_RATING,
                false);

        NotificationModel user3 = new NotificationModel();
        user1.setEmployerNotificationModel(
                TestCosntants.User3.EMPLOYEE_ID,
                TestConstants.User3.ACCOUNT_NAME,
                TestConstants.User3.JOB_TITLE,
                TestConstants.User3.USER_RATING,
                true);

        storedUsers = asList(user1, user2, user3);
        employerNotifications = asList(user1, user2);
        emptyNotifications = new ArrayList<>();
    }

    @Test
    public void ifUnreadEmployeeNotifications() {
        assertEquals(employeeNotifications, mockController.filterByRead(storedPosts));
    }

    @Test
    public void ifUnreadEmployerNotifications() {
        assertEquals(employerNotifications, mockController.filterByRead(storedUsers));
    }

    @Test
    public void ifRelevantToEmployee() {
        relevantUser.id = TestConstants.User1.EMPLOYEE_ID;
        relevantUser.name = TestConstants.User1.ACCOUNT_NAME;
        relevantUser.favouriteJobTypes = List.of(FieldConstants.JOB_CATEGORIES.TECHNOLOGY);

        assertTrue(mockController.)
    }
}
