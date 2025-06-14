package com.example.quickcash.utils;


public class Response<T> {
    public boolean success;
    public T data;
    public String message;

    public Response(boolean success, T data, String message) {
        this.success = success;
        this.data = data;
        this.message = message;
    }
}