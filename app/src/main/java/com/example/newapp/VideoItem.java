package com.example.newapp;

import android.net.Uri;

import java.util.ArrayList;
import java.util.List;

public class VideoItem {
    private String id; // Unique ID from Firestore
    private String name;
    private final Uri uri;
    private boolean isLiked;
    private int likeCount;
    private final List<CommentItem> comments; // This will now be populated from Firestore

    public VideoItem(String name, Uri uri) {
        this.name = name;
        this.uri = uri;
        this.isLiked = false;
        this.likeCount = 0;
        this.comments = new ArrayList<>();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Uri getUri() {
        return uri;
    }

    public boolean isLiked() {
        return isLiked;
    }

    public void setLiked(boolean liked) {
        isLiked = liked;
    }

    public int getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(int likeCount) {
        this.likeCount = likeCount;
    }

    // We keep these methods to manage the locally displayed comments
    public List<CommentItem> getComments() {
        return comments;
    }

    public int getCommentCount() {
        return comments.size();
    }

    public void addComment(CommentItem comment) {
        this.comments.add(0, comment);
    }
    
    public void setComments(List<CommentItem> comments) {
        this.comments.clear();
        this.comments.addAll(comments);
    }
}
