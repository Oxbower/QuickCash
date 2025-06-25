package com.example.quickcash.models;

import com.example.quickcash.utils.FirebaseCallback;
public class PostModel extends BaseModel {
    public String posterId;
    public String title;
    public String address;
    public String duration;
    public String pay;
    public String description;
    public String jobType;

    public PostModel() {}
    public void setPostModel(String posterId, String title, String address, String duration, String pay, String description, String jobType) {
        this.posterId = posterId;
        this.title = title;
        this.address = address;
        this.duration = duration;
        this.pay = pay;
        this.description = description;
        this.jobType = jobType;
    }

    public void writeDocument() {
        // logic to be implemented
    }

    public <T> void readDocument(FirebaseCallback<T> callback, Class<T> objectClass) {
        // logic to be implemented
    }
}
