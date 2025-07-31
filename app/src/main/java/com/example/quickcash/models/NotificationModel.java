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
    public String posterName;
    public String postId;
    public String postTitle;
    public String postCategory;
    public String postDate;
    public String payRate;
    public String duration;
    public String urgency;
    public String rating;
    public boolean read;
    public String matchedUserId;
    public String matchedUserName;

    public NotificationModel() {}

    public void setEmployeeNotificationModel(String userId, String posterName, String postId, String postTitle, String postCategory, String payRate, String duration, String urgency, String postDate) {
        this.notificationId = postId;
        this.posterName = posterName;
        this.postDate = postDate;
        this.userId = userId;
        this.postId = postId;
        this.postTitle = postTitle;
        this.postCategory = postCategory;
        this.payRate = payRate;
        this.duration = duration;
        this.urgency = urgency;
        this.read = false;
    }

    public void setEmployerNotificationModel(String userId, String postId, String postTitle, String postCategory, String matchedUserId, String matchedUserName, String rating) {
        this.notificationId = postId + matchedUserId;
        this.userId = userId;
        this.postId = postId;
        this.postTitle = postTitle;
        this.postCategory = postCategory;
        this.matchedUserId = matchedUserId;
        this.matchedUserName = matchedUserName;
        this.rating = rating;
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
