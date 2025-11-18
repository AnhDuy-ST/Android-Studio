package com.example.newapp;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

// Reverted to a simpler version that only shows the current user's profile.
public class ProfileFragment extends Fragment implements ProfileVideoAdapter.OnVideoClickListener {

    private SharedViewModel sharedViewModel;
    private ImageView profileImage;
    private TextView profileUsername, profileBio, videoCountText, followersCountText, likesCountText;
    private LinearLayout buttonsLayout;
    private FirebaseAuth mAuth;
    private ProfileVideoAdapter videoAdapter;

    private ActivityResultLauncher<String> requestPermissionLauncher;
    private ActivityResultLauncher<Intent> pickImageLauncher;
    private Uri newImageUri = null;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
        mAuth = FirebaseAuth.getInstance();
        registerActivityLaunchers();
    }

    private void registerActivityLaunchers() {
        pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                    newImageUri = result.getData().getData();
                    Toast.makeText(getContext(), "Ảnh đại diện đã được chọn", Toast.LENGTH_SHORT).show();
                }
            });

        requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    pickImage();
                } else {
                    Toast.makeText(getContext(), "Permission denied to read images", Toast.LENGTH_SHORT).show();
                }
            });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        profileImage = view.findViewById(R.id.profile_image);
        profileUsername = view.findViewById(R.id.profile_username);
        profileBio = view.findViewById(R.id.profile_bio);
        videoCountText = view.findViewById(R.id.video_count_text);
        followersCountText = view.findViewById(R.id.followers_count_text);
        likesCountText = view.findViewById(R.id.likes_count_text);
        buttonsLayout = view.findViewById(R.id.buttons_layout);
        Button editProfileButton = view.findViewById(R.id.edit_profile_button);
        Button logoutButton = view.findViewById(R.id.logout_button);
        RecyclerView videosRecyclerView = view.findViewById(R.id.videos_grid_recycler_view);
        
        // Setup video grid
        videoAdapter = new ProfileVideoAdapter(getContext(), this);
        videosRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        videosRecyclerView.setAdapter(videoAdapter);

        // Always show buttons and observe our own profile data
        buttonsLayout.setVisibility(View.VISIBLE);
        observeViewModel();

        editProfileButton.setOnClickListener(v -> showEditProfileDialog());
        logoutButton.setOnClickListener(v -> logout());
    }

    private void observeViewModel() {
        sharedViewModel.getUsername().observe(getViewLifecycleOwner(), username -> profileUsername.setText(username));
        sharedViewModel.getBio().observe(getViewLifecycleOwner(), bio -> profileBio.setText(bio));
        sharedViewModel.getProfileImageUri().observe(getViewLifecycleOwner(), uri -> {
            if (getContext() != null) {
                Glide.with(getContext()).load(uri).circleCrop().placeholder(android.R.drawable.sym_def_app_icon).into(profileImage);
            }
        });

        sharedViewModel.getPlaylist().observe(getViewLifecycleOwner(), playlist -> {
            if (playlist != null) {
                List<VideoItem> userVideos = new ArrayList<>();
                long totalLikes = 0;
                for (VideoItem item : playlist) {
                    if (!"android.resource".equals(item.getUri().getScheme())) {
                        userVideos.add(item);
                        totalLikes += item.getLikeCount();
                    }
                }
                videoAdapter.setVideos(userVideos);
                videoCountText.setText(NumberFormatter.format(userVideos.size()));
                likesCountText.setText(NumberFormatter.format(totalLikes));
                followersCountText.setText(NumberFormatter.format(66666));
            }
        });
    }

    @Override
    public void onVideoClick(VideoItem videoItem) {
        sharedViewModel.selectVideoForNavigation(videoItem);
        BottomNavigationView navView = getActivity().findViewById(R.id.bottom_nav_view);
        if (navView != null) {
            navView.setSelectedItemId(R.id.navigation_home);
        }
    }

    private void logout() {
        mAuth.signOut();
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void showEditProfileDialog() {
        if (getContext() == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = requireActivity().getLayoutInflater().inflate(R.layout.dialog_edit_profile, null);

        final EditText editUsername = dialogView.findViewById(R.id.edit_username);
        final EditText editBio = dialogView.findViewById(R.id.edit_bio);
        final Button changeAvatarButton = dialogView.findViewById(R.id.change_avatar_button);

        editUsername.setText(sharedViewModel.getUsername().getValue());
        editBio.setText(sharedViewModel.getBio().getValue());
        changeAvatarButton.setOnClickListener(v -> checkPermissionAndPickImage());

        builder.setView(dialogView)
            .setTitle("Sửa hồ sơ")
            .setPositiveButton("Lưu", (dialog, id) -> {
                String newUsername = editUsername.getText().toString();
                String newBio = editBio.getText().toString();
                sharedViewModel.updateProfile(newUsername, newBio, newImageUri);
                newImageUri = null; 
            })
            .setNegativeButton("Hủy", (dialog, id) -> dialog.cancel());

        builder.create().show();
    }

    private void checkPermissionAndPickImage() {
        String permission = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            ? Manifest.permission.READ_MEDIA_IMAGES
            : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (getContext() != null && ContextCompat.checkSelfPermission(getContext(), permission) == PackageManager.PERMISSION_GRANTED) {
            pickImage();
        } else {
            requestPermissionLauncher.launch(permission);
        }
    }

    private void pickImage() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        pickImageLauncher.launch(intent);
    }
}
