package com.example.quickcash.utils;

import androidx.annotation.NonNull;

import com.example.quickcash.models.PostModel;

import org.jetbrains.annotations.Contract;

import java.util.ArrayList;

public class PostAggregator {
    private ArrayList<PostModel> allPosts;
    private ArrayList<PostModel> openPosts;
    private ArrayList<PostModel> deletedPosts;

    public PostAggregator() {
        // Add logic.
    }

    @NonNull
    @Contract(" -> new")
    public static ArrayList<PostModel> compilePostingsList() {
        // Add logic.
        // Potentially the readDatabaseActiveCollection method.
        return new ArrayList<>();
    }

    private void initializeOpenPostings() {
        // Add logic.
    }

    private void initializeDeletedPostings() {
        // Add logic.
    }

    private void fillPostingsList(ArrayList<PostModel> postingsList) {
        // Add logic.
    }

    public ArrayList<PostModel> search(String searchParams) {
        // Add logic.
        return new ArrayList<>();
    }

    public ArrayList<PostModel> getAllPosts() {
        // Add logic.
        return new ArrayList<>();
    }

    public ArrayList<PostModel> getOpenPosts() {
        // Add logic.
        return new ArrayList<>();
    }

    public ArrayList<PostModel> getDeletedPosts() {
        // Add logic.
        return new ArrayList<>();
    }

    public ArrayList<PostModel> filterByEmployers(ArrayList<String> employers) {
        // Add logic.
        // US3 needs to add Employer as a field; auto-assigned but visible as a button in post -KP.
        return new ArrayList<>();
    }

    public ArrayList<PostModel> filterByCategory(ArrayList<String> categories) {
        // Add logic.
        return new ArrayList<>();
    }

    public ArrayList<PostModel> filterByPayRange(String minPay, String maxPay) {
        // Add logic.
        return new ArrayList<>();
    }

    public ArrayList<PostModel> filterByDuration(String duration) {
        // Add logic.
        return new ArrayList<>();
    }
}
