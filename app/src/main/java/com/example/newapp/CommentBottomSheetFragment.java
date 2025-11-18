package com.example.newapp;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.Objects;

// Final, stable version that works with the local SharedViewModel.
public class CommentBottomSheetFragment extends BottomSheetDialogFragment {

    private static final String ARG_VIDEO_URI = "video_uri";
    private CommentsAdapter commentsAdapter;
    private SharedViewModel sharedViewModel;
    private RecyclerView commentsRecyclerView;
    private EditText commentEditText;
    private VideoItem currentVideo;

    public static CommentBottomSheetFragment newInstance(String videoUri) {
        CommentBottomSheetFragment fragment = new CommentBottomSheetFragment();
        Bundle args = new Bundle();
        args.putString(ARG_VIDEO_URI, videoUri);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_comments, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        commentsRecyclerView = view.findViewById(R.id.comments_recycler_view);
        commentEditText = view.findViewById(R.id.comment_edit_text);
        ImageButton sendCommentButton = view.findViewById(R.id.send_comment_button);

        String videoUriString = null;
        if (getArguments() != null) {
            videoUriString = getArguments().getString(ARG_VIDEO_URI);
        }

        if (videoUriString == null) {
            dismiss();
            return;
        }

        // Find the video in the local playlist
        Uri videoUri = Uri.parse(videoUriString);
        findVideoInViewModel(videoUri);

        if (currentVideo == null) {
            dismiss();
            return;
        }

        setupRecyclerView();
        sendCommentButton.setOnClickListener(v -> sendComment());
    }

    private void findVideoInViewModel(Uri videoUri) {
        if (sharedViewModel.getPlaylist().getValue() != null) {
            for (VideoItem item : sharedViewModel.getPlaylist().getValue()) {
                if (Objects.equals(item.getUri(), videoUri)) {
                    currentVideo = item;
                    break;
                }
            }
        }
    }

    private void setupRecyclerView() {
        // ** THE FIX IS HERE **
        // Use the no-argument constructor and then set the comments.
        commentsAdapter = new CommentsAdapter();
        commentsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        commentsRecyclerView.setAdapter(commentsAdapter);
        commentsAdapter.setComments(currentVideo.getComments());
    }

    private void sendComment() {
        String commentText = commentEditText.getText().toString().trim();
        String username = sharedViewModel.getUsername().getValue();
        if (username == null) username = "@guest";

        if (!commentText.isEmpty() && currentVideo != null) {
            CommentItem newComment = new CommentItem(username, commentText);

            // ** THE SECOND FIX IS HERE **
            // 1. Call the ViewModel to persist the comment and update the underlying data model.
            sharedViewModel.addComment(currentVideo, newComment);

            // 2. The currentVideo object is now updated, so refresh the adapter with its new list.
            commentsAdapter.setComments(currentVideo.getComments());
            
            commentEditText.setText("");
        }
    }
}
