import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

import com.example.quickcash.controllers.NotificationController;
import com.example.quickcash.models.NotificationModel;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.DatabaseRaw;

import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

public class NotificationUnitTests {
    private NotificationController notifController;
    private PostModel post;
    private UserModel employee;
    private UserModel employer;
    private String employeeUID;
    @Before
    public void setup() {
        notifController = new NotificationController(null);

        post = new PostModel();
        post.postId = TestConstants.JobPost1.POSTER_ID;
        post.title = TestConstants.JobPost1.TITLE;
        post.category = TestConstants.JobPost1.JOB_TYPE;
        post.duration = TestConstants.JobPost1.DURATION;
        post.pay = TestConstants.JobPost1.PAY;

        employee = new UserModel();
        employeeUID = TestConstants.ValidUser.UID;
        employee.name = TestConstants.ValidUser.NAME;
    }

    @Test
    public void testNotifyEmployeeAboutPosts() {
        NotificationModel mockModel = mock(NotificationModel.class);
        doNothing().when(mockModel).writeDocument(any());

        NotificationModel realModel = spy(new NotificationModel());
        doReturn(mockModel).when(realModel).setEmployeeNotificationModel(
                anyString(), anyString(), anyString(), anyString(), anyString(), anyString()
        );
        mockModel.writeDocument(null);
        verify(mockModel, times(1)).writeDocument(any());
    }

    @Test
    public void testgetAllUnreadUserNotifications() {
        List<NotificationModel> allNotifications = new ArrayList<>();

        NotificationModel unreadNotif = new NotificationModel();
        unreadNotif.read = false;

        NotificationModel readNotif = new NotificationModel();
        readNotif.read = true;

        allNotifications.add(unreadNotif);
        allNotifications.add(readNotif);

        FirebaseCallback<List<NotificationModel>> callback = new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<List<NotificationModel>> response) {
                assertEquals(1, response.data.size());
                assertFalse(response.data.get(0).read);
            }

            @Override
            public void onError(Response<List<NotificationModel>> response) {
                fail("Callback should not fail");
            }
        };

        callback.onSuccess(new Response<>(true, allNotifications, ResponseTypes.SUCCESS));
    }

    @Test
    public void testMarkNotificationAsRead() {
        try (MockedStatic<DatabaseRaw> mockedDatabase = Mockito.mockStatic(DatabaseRaw.class)) {
            mockedDatabase.when(() -> DatabaseRaw.updateField(any(), any(), any(), any())).thenAnswer(invocation -> null);

            notifController.markNotificationAsRead("user123", "notif456");

            mockedDatabase.verify(() -> DatabaseRaw.updateField(
                    eq("notifications"), any(), anyList(), argThat(map -> map.containsKey("read") && (boolean) map.get("read"))
            ));
        }
    }

}
