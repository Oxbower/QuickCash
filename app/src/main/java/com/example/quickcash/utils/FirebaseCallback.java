package com.example.quickcash.utils;

public interface FirebaseCallback<T> {
    void onSuccess(T data);
    void onError(Exception e);
}