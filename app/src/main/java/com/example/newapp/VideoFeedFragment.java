package com.example.newapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import java.util.List;

public class VideoFeedFragment extends Fragment {

    private PlaylistAdapter playlistAdapter;
    private SharedViewModel sharedViewModel;
    private ViewPager2 viewPagerVideos;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_video_feed, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewPagerVideos = view.findViewById(R.id.viewPagerVideos);
        playlistAdapter = new PlaylistAdapter(this);
        viewPagerVideos.setAdapter(playlistAdapter);

        observeViewModel();
    }

    private void observeViewModel() {
        // Observe playlist changes
        sharedViewModel.getPlaylist().observe(getViewLifecycleOwner(), videoItems -> {
            if (videoItems != null) {
                playlistAdapter.setVideos(videoItems);
            }
        });

        // Observe navigation trigger
        sharedViewModel.getNavigateToVideo().observe(getViewLifecycleOwner(), videoItem -> {
            if (videoItem != null) {
                List<VideoItem> currentPlaylist = sharedViewModel.getPlaylist().getValue();
                if (currentPlaylist != null) {
                    int position = -1;
                    for (int i = 0; i < currentPlaylist.size(); i++) {
                        if (currentPlaylist.get(i).getUri().equals(videoItem.getUri())) {
                            position = i;
                            break;
                        }
                    }

                    if (position != -1) {
                        viewPagerVideos.setCurrentItem(position, false); // false for immediate snap
                    }
                }
                // Reset the navigation event after handling it
                sharedViewModel.doneNavigating();
            }
        });
    }
}
