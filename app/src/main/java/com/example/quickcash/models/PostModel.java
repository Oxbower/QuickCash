package com.example.quickcash.models;

import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.DatabaseCollections;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.firebase.DatabaseRaw;
import com.example.quickcash.utils.lib.UUIDGenerator;
import com.google.firebase.database.Exclude;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PostModel extends BaseModel<PostModel> implements Serializable {
    @Exclude
    public UniqueID id;
    public String postId;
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
    public String employerName;
    public String employerId;
    public String employeeName;
    public String employeeId;
    public boolean deleted;
    public boolean completed;
    public boolean accepted;
    public double latitude;
    public double longitude;
    public String transactionID;
    public boolean ratedByEmployer;
    public boolean ratedByEmployee;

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
        this.employeeId = "";
        this.employeeName = "";
        this.transactionID = "";
        this.deleted = false;
        this.accepted = false;
        this.completed = false;
        this.ratedByEmployer = false;
        this.ratedByEmployee = false;
        this.latitude = 0;
        this.longitude = 0;
    }

    public void genID (String poster) {
        this.postId = UUIDGenerator.generateUUID();
        this.id = new UniqueID(authManager.getUID(), this.postId);
        this.employerId = authManager.getUID();
        this.employerName = poster;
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

    public void setRatedByEmployer() {
        this.ratedByEmployer = true;
    }

    public void setRatedByEmployee() {
        this.ratedByEmployee = true;
    }

    public void writeDocument(FirebaseCallback<PostModel> callback) {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(this.id.postId);
        DatabaseRaw.writeDatabase(DatabaseCollections.POST_COLLECTION, callback, nestedDoc, this);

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
        if (id == null) id = new UniqueID(employerId, UUIDGenerator.generateUUID());
        this.id.employerId = employerId;
    }

    public void setEmployerName(String employerName) {
        this.employerName = employerName;
    }

    public void updateAcceptedTag(FirebaseCallback<PostModel> callback, AuthManager auth) {
        List<String> nestedPath = new ArrayList<>();
        nestedPath.add(postId);
        setAccepted(true);

        Map<String, Object> fieldsToUpdate = new HashMap<>();
        fieldsToUpdate.put(FieldConstants.PostModelAttributes.ACCEPTED, true);
        fieldsToUpdate.put(FieldConstants.PostModelAttributes.EMPLOYEE_ID, auth.getUID());
        fieldsToUpdate.put(FieldConstants.PostModelAttributes.EMPLOYEE_NAME, auth.getUserModel().name);
        DatabaseRaw.updateField(DatabaseCollections.POST_COLLECTION, callback, nestedPath, fieldsToUpdate);
    }

    public void updateCompletedTag(FirebaseCallback<PostModel> callback, String transactionID) {
        List<String> nestedPath = new ArrayList<>();
        nestedPath.add(postId);
        setCompleted(true);

        Map<String, Object> fieldsToUpdate = new HashMap<>();
        fieldsToUpdate.put(FieldConstants.PostModelAttributes.COMPLETED, true);
        fieldsToUpdate.put(FieldConstants.PostModelAttributes.TRANSACTION_ID, transactionID);
        DatabaseRaw.updateField(DatabaseCollections.POST_COLLECTION, callback, nestedPath, fieldsToUpdate);
    }

    public void updateDeletedTag(FirebaseCallback<PostModel> callback) {
        List<String> nestedPath = new ArrayList<>();
        nestedPath.add(postId);
        setDeleted(true);

        Map<String, Object> fieldsToUpdate = new HashMap<>();
        fieldsToUpdate.put(FieldConstants.PostModelAttributes.DELETED, true);
        DatabaseRaw.updateField(DatabaseCollections.POST_COLLECTION, callback, nestedPath, fieldsToUpdate);
    }

    public void updateRatedByTag(FirebaseCallback<UserModel> callback, String userType) {
        List<String> nestedPath = new ArrayList<>();
        Map<String, Object> fieldsToUpdate = new HashMap<>();
        nestedPath.add(postId);

        if (userType.equals(FieldConstants.ROLE_TYPES.EMPLOYER)) {
            setRatedByEmployer();
            fieldsToUpdate.put(FieldConstants.PostModelAttributes.RATED_BY_EMPLOYER, true);
        } else {
            setRatedByEmployee();
            fieldsToUpdate.put(FieldConstants.PostModelAttributes.RATED_BY_EMPLOYEE, true);
        }

        DatabaseRaw.updateField(DatabaseCollections.POST_COLLECTION, callback, nestedPath, fieldsToUpdate);
    }

    public void updateField(FirebaseCallback<Void> callback, List<String> nestedDoc, Map<String, Object> fieldsToUpdate) {
        DatabaseRaw.updateField(DatabaseCollections.POST_COLLECTION, callback, nestedDoc, fieldsToUpdate);
    }
    public void setLatitude(double lat) {
        this.latitude = lat;
    }

    public void setLongitude(double lon) {
        this.longitude = lon;
    }
}
