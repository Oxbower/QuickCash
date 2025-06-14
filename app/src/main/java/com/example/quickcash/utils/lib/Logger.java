package com.example.quickcash.utils.lib;

import android.util.Log;

public final class Logger {
    public static void success(String TAG, String message) {
        Log.i(TAG, String.format("[SUCCESS]: %s", message));
    }

    public static void error(String TAG, String message) {
        Log.e(TAG, String.format("[ERROR]: %s", message));
    }

    public static void info(String TAG, String message) {
        Log.i(TAG, String.format("[INFO]: %s", message));
    }

    public static void debug(String TAG, String message) {
        Log.d(TAG, String.format("[DEBUG]: %s", message));
    }

    public static void warning(String TAG, String message) {
        Log.w(TAG, String.format("[WARNING]: %s", message));
    }
}
