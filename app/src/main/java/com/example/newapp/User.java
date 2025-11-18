package com.example.newapp;

// This class defines the public profile for a user stored in Firestore.
public class User {
    private String uid;
    private String username;
    private String bio; // Re-adding the bio field
    private String profileImageUrl;

    // Firestore requires a public no-argument constructor
    public User() {}

    public User(String uid, String username, String bio, String profileImageUrl) {
        this.uid = uid;
        this.username = username;
        this.bio = bio;
        this.profileImageUrl = profileImageUrl;
    }

    // Getters and setters
    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }
}
