package com.example.newapp;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;

// Reverted to a simple version that saves videos locally via SharedViewModel.
public class PostFragment extends Fragment {

    private VideoView videoPreview;
    private EditText titleEditText;
    private Button selectVideoButton, postButton;

    private Uri videoUri = null;
    private ActivityResultLauncher<Intent> videoPickerLauncher;
    private SharedViewModel sharedViewModel;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);

        videoPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                        videoUri = result.getData().getData();
                        // Persist permission for the URI
                        final int takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
                        requireActivity().getContentResolver().takePersistableUriPermission(videoUri, takeFlags);

                        videoPreview.setVideoURI(videoUri);
                        videoPreview.start();
                        videoPreview.setVisibility(View.VISIBLE);
                        postButton.setEnabled(true);
                    }
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_post, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        videoPreview = view.findViewById(R.id.video_preview);
        titleEditText = view.findViewById(R.id.title_edit_text);
        selectVideoButton = view.findViewById(R.id.select_video_button);
        postButton = view.findViewById(R.id.post_button);

        selectVideoButton.setOnClickListener(v -> openVideoPicker());
        postButton.setOnClickListener(v -> postVideo());
    }

    private void openVideoPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("video/*");
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        videoPickerLauncher.launch(intent);
    }

    private void postVideo() {
        String title = titleEditText.getText().toString().trim();
        if (videoUri == null || TextUtils.isEmpty(title)) {
            Toast.makeText(getContext(), "Vui lòng chọn video và nhập tiêu đề", Toast.LENGTH_SHORT).show();
            return;
        }

        // Add video to the local list via SharedViewModel
        sharedViewModel.addVideo(new VideoItem(title, videoUri));

        Toast.makeText(getContext(), "Đăng video thành công!", Toast.LENGTH_SHORT).show();

        // Navigate to Home screen
        if (getActivity() != null) {
            BottomNavigationView navView = getActivity().findViewById(R.id.bottom_nav_view);
            if (navView != null) {
                navView.setSelectedItemId(R.id.navigation_home);
            }
        }
    }
}
