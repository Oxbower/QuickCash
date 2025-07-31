package com.example.quickcash.utils.lib;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class GenericAdapter<T> extends RecyclerView.Adapter<GenericAdapter.GenericViewHolder> {
    private final List<T> items;
    private final @LayoutRes int layoutRes;
    private final ViewBinder<T> binder;

    public GenericAdapter(List<T> items, @LayoutRes int layoutRes, ViewBinder<T> binder) {
        this.items = items;
        this.layoutRes = layoutRes;
        this.binder  = binder;
    }

    @NonNull @Override
    public GenericViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(layoutRes, parent, false);
        return new GenericViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull GenericViewHolder holder, int position) {
        T item = items.get(position);
        binder.bind(holder.itemView, item, position);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class GenericViewHolder extends RecyclerView.ViewHolder {
        public GenericViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}
