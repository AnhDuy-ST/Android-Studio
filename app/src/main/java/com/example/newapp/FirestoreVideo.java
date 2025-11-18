package com.example.newapp;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

// This class defines the data structure for a video stored in Firestore.
public class FirestoreVideo {

    private String videoUrl;
    private String title;
    private String userId;
    private String username;
    private @ServerTimestamp Date timestamp;

    // Required no-argument constructor for Firestore
    public FirestoreVideo() {}

    public FirestoreVideo(String videoUrl, String title, String userId, String username) {
        this.videoUrl = videoUrl;
        this.title = title;
        this.userId = userId;
        this.username = username;
    }

    // Getters
    public String getVideoUrl() {
        return videoUrl;
    }

    public String getTitle() {
        return title;
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public Date getTimestamp() {
        return timestamp;
    }
}
