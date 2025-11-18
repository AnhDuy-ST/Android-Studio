package com.example.newapp;

public class CommentItem {
    private final String username;
    private final String text;

    public CommentItem(String username, String text) {
        this.username = username;
        this.text = text;
    }

    public String getUsername() {
        return username;
    }

    public String getText() {
        return text;
    }
}
