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
    public String posterName;
    public boolean deleted;
    public boolean completed;
    public boolean accepted;


    public class UniqueID extends PostModel {
        @Exclude
        public String postId;
        public String employerId;

        public UniqueID (String employerId, String uuid) {
            this.employerId = employerId;
            this.postId = uuid;
        }
    }

    public PostModel() {}

    public void setPostModel(
            String title,
            String address,
            String duration,
            String durationUnit,
            String rate,
            String pay,
            String description,
            String category,
            String startDate,
            String urgency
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
        this.accepted = false;
        this.completed = false;
    }

    public void genID (String poster) {
        this.id = new UniqueID(user.getUID(), UUIDGenerator.generateUUID());
        this.posterName = poster;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public boolean isAccepted() {
        return this.accepted;
    }

    public void setAccepted(boolean accepted) {
        this.accepted = accepted;
    }

    public boolean isDeleted() {
        return this.deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public void writeDocument(FirebaseCallback<PostModel> callback) {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(this.id.postId);
        DatabaseRaw.writeDatabase(DatabaseCollections.POST_COLLECTION, callback, nestedDoc, this);

        // nestedDoc.removeAll(); ?? -KP.
        nestedDoc.clear();
        nestedDoc.add(this.category);
        nestedDoc.add(this.id.postId);
        DatabaseRaw.writeDatabase(DatabaseCollections.CATEGORY_COLLECTION, callback, nestedDoc, id);
    }

    public void readDocument(FirebaseCallback<PostModel> callback, List<String> nestedDoc, Class<PostModel> objectClass) {
        DatabaseRaw.readDatabaseStaticSingleValue(DatabaseCollections.POST_COLLECTION, callback, nestedDoc, objectClass);
    }

    public void readListDocument(FirebaseCallback<List<PostModel>> callback, List<String> nestedDoc, Class<PostModel> objectClass) {
        DatabaseRaw.readDatabaseStaticCollection(DatabaseCollections.POST_COLLECTION, callback, nestedDoc, objectClass);
    }

    @Exclude
    public void setEmployerID(String employerId) {
        if (id == null) {
            id = new UniqueID(employerId, UUIDGenerator.generateUUID());
        }
        this.id.employerId = employerId;
    }

    public void setPosterName(String posterName) {
        this.posterName = posterName;
    }

    public void updateCompletionStatus(FirebaseCallback<PostModel> callback, String postId, boolean accepted) {
        List<String> nestedPath = new ArrayList<>();
        nestedPath.add(postId);
        setAccepted(true);

        DatabaseRaw.updateField(
                DatabaseCollections.POST_COLLECTION,
                callback,
                nestedPath,
                "accepted",
                accepted
        );
    }

    public void updateCompletedStatus(FirebaseCallback<Void> callback, String postId, boolean completed) {
        List<String> nestedPath = new ArrayList<>();
        nestedPath.add(postId);
        setCompleted(true);

        DatabaseRaw.updateField(
                DatabaseCollections.POST_COLLECTION,
                callback,
                nestedPath,
                "completed",
                completed
        );
    }

    public void updateDeletedStatus(FirebaseCallback<PostModel> callback, String postId, boolean deleted) {
        List<String> nestedPath = new ArrayList<>();
        nestedPath.add(postId);
        setDeleted(true);

        DatabaseRaw.updateField(
                DatabaseCollections.POST_COLLECTION,
                callback,
                nestedPath,
                "deleted",
                deleted
        );
    }
}
