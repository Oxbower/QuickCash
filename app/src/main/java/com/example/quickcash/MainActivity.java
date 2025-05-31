package com.example.quickcash;

import android.content.Intent;
import android.os.Bundle;

import com.example.quickcash.activities.Dashboard;
import com.example.quickcash.activities.Login;
import com.example.quickcash.utils.firebase.DatabaseConn;

public class MainActivity extends RunApp {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        DatabaseConn dbConn = new DatabaseConn(ENV.FIREBASE_URL);
        db = dbConn.getDBRef();

        if (isLoggedIn()) {
            startActivity(new Intent(this, Dashboard.class));
        } else {
            startActivity(new Intent(this, Login.class));
        }

        finish();
    }

    protected boolean isLoggedIn() {
        return false;
    }
}