package com.example.quickcash.models;

import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.DatabaseCollections;
import com.example.quickcash.utils.firebase.DatabaseRaw;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class NotificationModel extends BaseModel<NotificationModel> implements Serializable {
    public String notificationId;
    public String userId;
    public String postId;
    public String postTitle;
    public String postCategory;
    public String payRate;
    public String duration;
    public boolean read;
    public String matchedUserId;
    public String matchedUserName;


    public NotificationModel() {}

    public void setEmployeeNotificationModel(String userId, String postId, String postTitle, String postCategory, String payRate, String duration) {
        this.notificationId = postId;
        this.userId = userId;
        this.postId = postId;
        this.postTitle = postTitle;
        this.postCategory = postCategory;
        this.payRate = payRate;
        this.duration = duration;
        this.read = false;
    }

    public void setEmployerNotificationModel(String userId, String postId, String postTitle, String postCategory, String matchedUserId, String matchedUserName) {
        this.notificationId = postId + matchedUserId;
        this.userId = userId;
        this.postId = postId;
        this.postTitle = postTitle;
        this.postCategory = postCategory;
        this.matchedUserId = matchedUserId;
        this.matchedUserName = matchedUserName;
        this.read = false;
    }

    public void writeDocument(FirebaseCallback<NotificationModel> callback) {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(userId);
        nestedDoc.add(notificationId);

        DatabaseRaw.writeDatabase(DatabaseCollections.NOTIFICATION_COLLECTION, callback, nestedDoc, this);
    }

    public void readDocument(FirebaseCallback<NotificationModel> callback, List<String> nestedDoc, Class<NotificationModel> objectClass) {
        DatabaseRaw.readDatabaseStaticSingleValue(DatabaseCollections.NOTIFICATION_COLLECTION, callback, nestedDoc, objectClass);
    }
}
