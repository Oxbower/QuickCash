package com.example.quickcash.activities;

import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;

import com.example.quickcash.RunApp;
import com.example.quickcash.controllers.PostController;

public class JobSearch extends RunApp {
    private Context viewContext;
    private PostController controller;
    private EditText searchBar;
    private ImageButton searchButton;
    private ImageButton filterButton;

    private ImageButton favouriteEmployersButton;
    private ImageButton favouriteJobTypesButton;
    private Spinner jobTypeFilter;
    private EditText minPay;
    private EditText maxPay;
    private EditText minDuration;
    private EditText maxDuration;
    private Spinner durationUnits;
    private Spinner urgencyFilter;

    private ImageButton homeButton;
    private ImageButton profileButton;
    private ImageButton postingsButton;
}
