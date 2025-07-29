package com.example.quickcash.models;

import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.constants.DatabaseCollections;
import com.example.quickcash.utils.constants.FieldConstants;
import com.example.quickcash.utils.firebase.DatabaseRaw;
import com.google.firebase.database.Exclude;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserModel extends BaseModel<UserModel> implements Serializable {
    @Exclude
    public String password; // This does not get saved to the database; only here to lessen args.
    public String email;
    public String phoneNumber;
    public String name;
    public String role;
    public int upRatings;
    public int downRatings;
    public boolean linkedPayPal;
    public float totalIncome;

    public UserModel() {}

    public void setUserModel(String email, String password, String name, String phoneNumber, String role) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.role = role;
        this.upRatings = 0;
        this.downRatings = 0;
        this.linkedPayPal = false;
        this.totalIncome = 0;
    }

    public void writeDocument(FirebaseCallback<UserModel> callback) {
        List<String> nestedDoc = new ArrayList<>();
        nestedDoc.add(authManager.getUID());
        DatabaseRaw.writeDatabase(DatabaseCollections.USER_COLLECTION, callback, nestedDoc, this);
    }

    public void readDocument(FirebaseCallback<UserModel> callback, List<String> nestedDoc, Class<UserModel> objectClass) {
        DatabaseRaw.readDatabaseStaticSingleValue(DatabaseCollections.USER_COLLECTION, callback, nestedDoc, objectClass);
    }

    public String getUID() {
        return authManager.getUID();
    }

    public String getPercentPositive() {
        if (this.upRatings + this.downRatings == 0) {
            return "Unrated";
        }
        int percent = Math.round(this.upRatings / (float) (this.upRatings + this.downRatings) * 100);
        return percent + "%";
    }

    public void updateRating(FirebaseCallback<UserModel> callback, List<String> nestedDoc, String ratingType) {
        Map<String, Object> fieldsToUpdate = new HashMap<>();
        fieldsToUpdate.put(ratingType, this.upRatings);
        DatabaseRaw.updateField(DatabaseCollections.USER_COLLECTION, callback, nestedDoc, fieldsToUpdate);
    }

    public void updateUserInformation(FirebaseCallback<Void> callback, List<String> nestedDoc, Map<String, Object> fieldsToUpdate) {
        DatabaseRaw.updateField(DatabaseCollections.USER_COLLECTION, callback, nestedDoc, fieldsToUpdate);
    }

    public void updateTotalIncome(FirebaseCallback<Void> callback, List<String> nestedDoc, float newTotalPay) {
        Map<String, Object> fieldsToUpdate = new HashMap<>();
        fieldsToUpdate.put(FieldConstants.UserModelAttributes.TOTAL_INCOME, newTotalPay);
        DatabaseRaw.updateField(DatabaseCollections.USER_COLLECTION, callback, nestedDoc, fieldsToUpdate);
    }

    public void linkPaypal (FirebaseCallback<UserModel> callback, List<String> nestedDoc) {
        this.linkedPayPal = true;
        Map<String, Object> fieldsToUpdate = new HashMap<>();
        fieldsToUpdate.put(FieldConstants.UserModelAttributes.PAYPAL_LINKED, true);
        DatabaseRaw.updateField(DatabaseCollections.USER_COLLECTION, callback, nestedDoc, fieldsToUpdate);
    }
}
