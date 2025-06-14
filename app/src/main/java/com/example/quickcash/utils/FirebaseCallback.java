package com.example.quickcash.utils;

public interface FirebaseCallback<T> {
    void onSuccess(Response<T> response);
    void onError(Response<T> response);
}