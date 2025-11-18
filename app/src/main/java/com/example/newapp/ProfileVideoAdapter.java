package com.example.newapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class ProfileVideoAdapter extends RecyclerView.Adapter<ProfileVideoAdapter.VideoViewHolder> {

    private final List<VideoItem> videoItems = new ArrayList<>();
    private final OnVideoClickListener onVideoClickListener;

    // Interface to handle clicks
    public interface OnVideoClickListener {
        void onVideoClick(VideoItem videoItem);
    }

    public ProfileVideoAdapter(Context context, OnVideoClickListener listener) {
        this.onVideoClickListener = listener;
    }

    public void setVideos(List<VideoItem> newVideos) {
        this.videoItems.clear();
        this.videoItems.addAll(newVideos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.profile_video_item, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        VideoItem currentItem = videoItems.get(position);
        holder.bind(currentItem, onVideoClickListener);
    }

    @Override
    public int getItemCount() {
        return videoItems.size();
    }

    static class VideoViewHolder extends RecyclerView.ViewHolder {
        ImageView thumbnail;

        public VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            thumbnail = itemView.findViewById(R.id.video_thumbnail);
        }

        void bind(final VideoItem videoItem, final OnVideoClickListener listener) {
            Glide.with(itemView.getContext())
                    .load(videoItem.getUri())
                    .into(thumbnail);

            // Set the click listener
            itemView.setOnClickListener(v -> listener.onVideoClick(videoItem));
        }
    }
}
