package com.example.quickcash.controllers;

import com.example.quickcash.models.NotificationModel;
import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.DatabaseCollections;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.firebase.DatabaseRaw;
import com.example.quickcash.utils.lib.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotificationController {
    public NotificationController() {}

    public NotificationModel buildNotification (PostModel post, UserModel user, boolean isEmployer) {
        NotificationModel notificationModel = new NotificationModel();

        if (isEmployer)
            notificationModel.setEmployerNotificationModel(post.employerId, post.postId, post.title, post.category, user.UID, user.name, user.getPercentPositive());
        else
            notificationModel.setEmployeeNotificationModel(user.UID, post.employerName, post.postId, post.title, post.category, post.pay, post.duration, post.urgency);

        return notificationModel;
    }

    public void pushNotificationAboutPost(NotificationModel notificationModel) {
        notificationModel.writeDocument(new FirebaseCallback<>() {
            @Override
            public void onSuccess(Response<NotificationModel> response) {
                Logger.success(EnvironmentConstants.NOTIFICATIONS_TAG, EnvironmentConstants.SUCCESSFUL_NOTIFICATION_SAVE);
            }

            @Override
            public void onError(Response<NotificationModel> response) {
                Logger.error(EnvironmentConstants.NOTIFICATIONS_TAG, EnvironmentConstants.FAILED_NOTIFICATION_SAVE);
            }
        });
    }

    public void getAllUnreadUserNotifications(String userId, FirebaseCallback<List<NotificationModel>> callback) {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(userId);

        DatabaseRaw.readDatabaseStaticCollection(
                DatabaseCollections.NOTIFICATION_COLLECTION,
                new FirebaseCallback<>() {
                    @Override
                    public void onSuccess(Response<List<NotificationModel>> response) {
                        List<NotificationModel> unreadNotifications = new ArrayList<>();
                        List<NotificationModel> notifications = response.data;
                        for (NotificationModel notification : notifications) {
                            if (!notification.read) {
                                unreadNotifications.add(notification);
                            }
                        }
                        callback.onSuccess(new Response<>(true, unreadNotifications, ResponseTypes.SUCCESS));
                    }

                    @Override
                    public void onError(Response<List<NotificationModel>> response) {
                        callback.onError(response);
                    }
                },
                nestedDoc,
                NotificationModel.class
        );
    }

    public void markNotificationAsRead(String userId, String notificationId) {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(userId);
        nestedDoc.add(notificationId);

        Map<String, Object> updates = new HashMap<>();
        updates.put("read", true);

        FirebaseCallback<Void> callback = new FirebaseCallback<Void>() {
            @Override
            public void onSuccess(Response<Void> response) {}

            @Override
            public void onError(Response<Void> response) {}
        };

        DatabaseRaw.updateField(DatabaseCollections.NOTIFICATION_COLLECTION, callback, nestedDoc, updates);
    }
}
