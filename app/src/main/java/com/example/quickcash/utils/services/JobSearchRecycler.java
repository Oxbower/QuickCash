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

import java.util.ArrayList;

public class JobSearchRecycler extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    LayoutInflater inflater;
    ArrayList<PostModel> posts;
    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;
    ItemClickListener listener;

    public JobSearchRecycler(Context context, ArrayList<PostModel> posts) {
        this.inflater = LayoutInflater.from(context);
        this.posts = posts;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_ITEM) {
            View view = this.inflater.inflate(R.layout.job_fragment, parent, false);
            return new PostItem(view);
        }
        throw new RuntimeException("Unknown item type!");
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof PostItem row) {
            PostModel currentPost = this.posts.get(position - 1);
            row.postTitle.setText(currentPost.title);
            row.employerName.setText(currentPost.posterName);
            row.jobType.setText(currentPost.category);
            row.startDate.setText(currentPost.startDate);
            row.pay.setText(currentPost.pay);
            row.duration.setText(currentPost.duration);
            row.urgency.setText(currentPost.urgency);
        }
    }

    @Override
    public int getItemViewType(int position) {
        if (isPositionHeader(position))
            return TYPE_HEADER;
        else return TYPE_ITEM;
    }

    private boolean isPositionHeader(int position) {
        return position == 0;
    }

    @Override
    public int getItemCount() {
        return this.posts.size() + 1;
    }

    public PostModel getPost(int position) {
        return this.posts.get(position - 1);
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
            itemView.setOnClickListener(view -> listener.onItemClick(view, getAdapterPosition()));
        }
    }

    public void setItemClickListener(ItemClickListener listener){
        this.listener=listener;
    }

    public interface ItemClickListener {
        public void onItemClick(View view, int position);
    }
}
