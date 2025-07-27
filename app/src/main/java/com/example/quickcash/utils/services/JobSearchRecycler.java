package com.example.quickcash.utils.services;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quickcash.R;
import com.example.quickcash.models.PostModel;

import java.util.List;

public class JobSearchRecycler extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    LayoutInflater inflater;
    public List<PostModel> posts;
    ItemClickListener listener;
    JobSearchRecycler recycler;

    public JobSearchRecycler(Context context, List<PostModel> posts) {
        this.inflater = LayoutInflater.from(context);
        this.posts = posts;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = this.inflater.inflate(R.layout.job_fragment, parent, false);
        return new PostItem(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof PostItem row) {
            PostModel currentPost = this.posts.get(position);
            row.postTitle.setText(currentPost.title);
            row.employerName.setText(currentPost.employerName);
            row.jobType.setText(currentPost.category);
            row.startDate.setText(currentPost.startDate);
            row.pay.setText(currentPost.pay);
            row.duration.setText(currentPost.duration);
            row.urgency.setText(currentPost.urgency);
        }
    }

    @Override
    public int getItemCount() {
        return this.posts.size();
    }

    public PostModel getPost(int position) {
        return this.posts.get(position);
    }

    class PostItem extends RecyclerView.ViewHolder {
        TextView postTitle;
        TextView employerName;
        TextView jobType;
        TextView startDate;
        TextView pay;
        TextView duration;
        TextView urgency;

        public PostItem(@NonNull View itemView) {
            super(itemView);
            postTitle = itemView.findViewById(R.id.postTitle);
            employerName = itemView.findViewById(R.id.employerName);
            jobType = itemView.findViewById(R.id.jobType);
            startDate = itemView.findViewById(R.id.startDate);
            pay = itemView.findViewById(R.id.pay);
            duration = itemView.findViewById(R.id.duration);
            urgency = itemView.findViewById(R.id.urgency);
            itemView.setOnClickListener(view -> listener.onItemClick(recycler, view, getAdapterPosition()));
        }
    }

    public void setItemClickListener(JobSearchRecycler recycler, ItemClickListener listener){
        this.listener = listener;
        this.recycler = recycler;
    }

    public interface ItemClickListener {
        public void onItemClick(JobSearchRecycler recycler, View view, int position);
    }
}
