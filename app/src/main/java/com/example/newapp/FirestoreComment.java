package com.example.newapp;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

// This class defines the data structure for a comment stored in Firestore.
public class FirestoreComment {

    private String text;
    private String userId;
    private String username;
    private @ServerTimestamp Date timestamp;

    // Required no-argument constructor for Firestore
    public FirestoreComment() {}

    public FirestoreComment(String text, String userId, String username) {
        this.text = text;
        this.userId = userId;
        this.username = username;
    }

    // Getters
    public String getText() {
        return text;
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
