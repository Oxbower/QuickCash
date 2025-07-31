package com.example.quickcash.utils.lib;

import android.view.View;

public interface ViewBinder<T> {
    void bind(View itemView, T item, int position);
}
