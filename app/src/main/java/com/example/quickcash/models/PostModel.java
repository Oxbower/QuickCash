package com.example.quickcash.models;

import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.DatabaseCollections;
import com.example.quickcash.utils.firebase.DatabaseRaw;
import com.example.quickcash.utils.lib.UUIDGenerator;
import com.google.firebase.database.Exclude;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class PostModel extends BaseModel<PostModel> implements Serializable {
    @Exclude
    public UniqueID id;
    public String title;
    public String address;
    public String duration;
    public String durationUnit;
    public String rate;
    public String pay;
    public String description;
    public String category;
    public String startDate;
    public String urgency;
    public boolean deleted;
    public boolean completed;
    public boolean activated;


    public class UniqueID extends PostModel {
        @Exclude
        public String postId;
        public String posterId;

        public UniqueID (String posterId, String uuid) {
            this.posterId = posterId;
            this.postId = uuid;
        }
    }

    public PostModel() {}

    public void setPostModel(
            String title,
            String address,
            String duration,
            String durationUnit,
            String pay,
            String description,
            String category,
            String startDate,
            String urgency,
            String rate
    ) {
        this.title = title;
        this.address = address;
        this.duration = duration;
        this.durationUnit = durationUnit;
        this.rate = rate;
        this.pay = pay;
        this.description = description;
        this.category = category;
        this.startDate = startDate;
        this.urgency = urgency;
        this.deleted = false;
        this.activated = false;
        this.completed = false;
    }

    public void genID () {
        this.id = new UniqueID(user.getUID(), UUIDGenerator.generateUUID());
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public boolean isActivated() {
        return activated;
    }

    public void setActivated(boolean activated) {
        this.activated = activated;
    }

    public void writeDocument(FirebaseCallback<PostModel> callback) {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(this.id.posterId);
        nestedDoc.add(this.id.postId);
        DatabaseRaw.writeDatabase(DatabaseCollections.POST_COLLECTION, callback, nestedDoc, this);

        nestedDoc.removeAll(nestedDoc);
        nestedDoc.add(this.category);
        nestedDoc.add(this.id.postId);
        DatabaseRaw.writeDatabase(DatabaseCollections.CATEGORY_COLLECTION, callback, nestedDoc, id);
    }

    public void updateCompletionStatus(FirebaseCallback<Void> callback, String postId, boolean completed) {
        List<String> nestedPath = new ArrayList<>();
        nestedPath.add(this.user.getUID());
        nestedPath.add(postId);

        DatabaseRaw.updateField(
                DatabaseCollections.POST_COLLECTION,
                callback,
                nestedPath,
                "completed",
                completed
        );
    }

    public void updateActivationStatus(FirebaseCallback<Void> callback, String postId, boolean activated) {
        List<String> nestedPath = new ArrayList<>();
        nestedPath.add(this.user.getUID());
        nestedPath.add(postId);

        DatabaseRaw.updateField(
                DatabaseCollections.POST_COLLECTION,
                callback,
                nestedPath,
                "activated",
                activated
        );
    }
    public void updateDeletedStatus(FirebaseCallback<Void> callback, String postId, boolean deleted) {
        List<String> nestedPath = new ArrayList<>();
        nestedPath.add(this.user.getUID());
        nestedPath.add(postId);

        DatabaseRaw.updateField(
                DatabaseCollections.POST_COLLECTION,
                callback,
                nestedPath,
                "deleted",
                deleted
        );
    }

    public void readDocument(FirebaseCallback<PostModel> callback, Class<PostModel> objectClass) {
        // logic to be implemented
    }
}
