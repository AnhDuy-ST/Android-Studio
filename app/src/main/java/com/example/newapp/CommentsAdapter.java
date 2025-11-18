package com.example.newapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class CommentsAdapter extends RecyclerView.Adapter<CommentsAdapter.ViewHolder> {

    // The adapter will manage its own list internally.
    private final List<CommentItem> comments = new ArrayList<>();

    // Use a no-argument constructor.
    public CommentsAdapter() {}

    // This method allows the fragment to update the list of comments.
    public void setComments(List<CommentItem> newComments) {
        this.comments.clear();
        if (newComments != null) {
            this.comments.addAll(newComments);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.comment_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CommentItem comment = comments.get(position);
        holder.username.setText(comment.getUsername());
        holder.commentText.setText(comment.getText());
    }

    @Override
    public int getItemCount() {
        return comments.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView username;
        TextView commentText;

        ViewHolder(View view) {
            super(view);
            username = view.findViewById(R.id.comment_username);
            commentText = view.findViewById(R.id.comment_text);
        }
    }
}
