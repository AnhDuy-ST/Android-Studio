package com.example.newapp;

import android.content.Context;
import android.content.Intent;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

// Final, stable version that works with the local SharedViewModel.
public class PlaylistAdapter extends RecyclerView.Adapter<PlaylistAdapter.VideoViewHolder> {

    private final List<VideoItem> videoItems = new ArrayList<>();
    private final Fragment parentFragment;

    public PlaylistAdapter(Fragment parentFragment) {
        this.parentFragment = parentFragment;
    }

    public void setVideos(List<VideoItem> newVideos) {
        this.videoItems.clear();
        this.videoItems.addAll(newVideos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.playlist_item, parent, false);
        return new VideoViewHolder(view, parentFragment);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        holder.bind(videoItems.get(position));
    }

    @Override
    public int getItemCount() {
        return videoItems.size();
    }

    @Override
    public void onViewAttachedToWindow(@NonNull VideoViewHolder holder) {
        super.onViewAttachedToWindow(holder);
        holder.play();
    }

    @Override
    public void onViewDetachedFromWindow(@NonNull VideoViewHolder holder) {
        super.onViewDetachedFromWindow(holder);
        holder.releasePlayer();
    }

    static class VideoViewHolder extends RecyclerView.ViewHolder {

        private final Fragment parentFragment;
        private final SharedViewModel sharedViewModel;
        PlayerView playerView;
        TextView usernameTextView, descriptionTextView, likeCountText, commentCountText;
        ImageButton likeButton, commentButton, shareButton, editTitleButton;
        ExoPlayer exoPlayer;
        VideoItem currentVideoItem;

        public VideoViewHolder(@NonNull View itemView, Fragment parentFragment) {
            super(itemView);
            this.parentFragment = parentFragment;
            this.sharedViewModel = new ViewModelProvider(parentFragment.requireActivity()).get(SharedViewModel.class);

            playerView = itemView.findViewById(R.id.player_view);
            usernameTextView = itemView.findViewById(R.id.username_text_view);
            descriptionTextView = itemView.findViewById(R.id.video_description_text_view);
            likeButton = itemView.findViewById(R.id.like_button);
            commentButton = itemView.findViewById(R.id.comment_button);
            shareButton = itemView.findViewById(R.id.share_button);
            editTitleButton = itemView.findViewById(R.id.edit_title_button);
            likeCountText = itemView.findViewById(R.id.like_count_text);
            commentCountText = itemView.findViewById(R.id.comment_count_text);
        }

        void bind(VideoItem videoItem) {
            this.currentVideoItem = videoItem;

            updateLikeButton(videoItem.isLiked());
            likeCountText.setText(NumberFormatter.format(videoItem.getLikeCount()));
            commentCountText.setText(NumberFormatter.format(videoItem.getCommentCount()));

            sharedViewModel.getUsername().observe(parentFragment.getViewLifecycleOwner(), username -> {
                usernameTextView.setText(username);
            });

            descriptionTextView.setText(videoItem.getName());

            setupClickListeners();
        }

        private void setupClickListeners() {
            playerView.setOnClickListener(v -> {
                if (exoPlayer != null && exoPlayer.isPlaying()) {
                    exoPlayer.pause();
                } else if (exoPlayer != null) {
                    exoPlayer.play();
                }
            });

            // Re-enable the like button
            likeButton.setOnClickListener(v -> {
                sharedViewModel.toggleLikeStatus(currentVideoItem);
            });

            // Re-enable the comment button
            commentButton.setOnClickListener(v -> {
                if (currentVideoItem != null) {
                    CommentBottomSheetFragment bottomSheet = CommentBottomSheetFragment.newInstance(currentVideoItem.getUri().toString());
                    bottomSheet.show(parentFragment.getChildFragmentManager(), "CommentBottomSheet");
                }
            });

            shareButton.setOnClickListener(v -> {
                Intent sendIntent = new Intent();
                sendIntent.setAction(Intent.ACTION_SEND);
                sendIntent.putExtra(Intent.EXTRA_TEXT, "Hãy xem video '" + currentVideoItem.getName() + "' trên MyNewApp!");
                sendIntent.setType("text/plain");

                Intent shareIntent = Intent.createChooser(sendIntent, "Chia sẻ video qua");
                itemView.getContext().startActivity(shareIntent);
            });

            editTitleButton.setOnClickListener(v -> showEditTitleDialog(itemView.getContext()));
        }

        private void showEditTitleDialog(Context context) {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Sửa tiêu đề video");

            final EditText input = new EditText(context);
            input.setInputType(InputType.TYPE_CLASS_TEXT);
            input.setText(currentVideoItem.getName());
            builder.setView(input);

            builder.setPositiveButton("Lưu", (dialog, which) -> {
                sharedViewModel.updateVideoTitle(currentVideoItem, input.getText().toString());
            });
            builder.setNegativeButton("Hủy", (dialog, which) -> dialog.cancel());

            builder.show();
        }

        private void updateLikeButton(boolean isLiked) {
            if (isLiked) {
                likeButton.setImageResource(android.R.drawable.btn_star_big_on);
            } else {
                likeButton.setImageResource(android.R.drawable.btn_star_big_off);
            }
        }

        public void play() {
            if (exoPlayer == null && currentVideoItem != null) {
                exoPlayer = new ExoPlayer.Builder(itemView.getContext()).build();
                playerView.setPlayer(exoPlayer);
                MediaItem mediaItem = MediaItem.fromUri(currentVideoItem.getUri());
                exoPlayer.setMediaItem(mediaItem);
                exoPlayer.setRepeatMode(Player.REPEAT_MODE_ONE);
                exoPlayer.prepare();
            }
            if (exoPlayer != null) {
                exoPlayer.play();
            }
        }

        public void releasePlayer() {
            if (exoPlayer != null) {
                exoPlayer.stop();
                exoPlayer.release();
                exoPlayer = null;
            }
        }
    }
}
