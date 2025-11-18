package com.example.newapp;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Final, stable version using SharedPreferences for all data.
public class SharedViewModel extends AndroidViewModel {

    private static final String PREFS_NAME = "video_playlist_prefs";
    private String keyUserVideos;
    private String keyUsername;
    private String keyProfileImageUri;
    private String keyBio;

    private final MutableLiveData<List<VideoItem>> playlist = new MutableLiveData<>();
    private final MutableLiveData<String> username = new MutableLiveData<>();
    private final MutableLiveData<String> bio = new MutableLiveData<>();
    private final MutableLiveData<Uri> profileImageUri = new MutableLiveData<>();
    private final MutableLiveData<VideoItem> navigateToVideo = new MutableLiveData<>();

    private final SharedPreferences sharedPreferences;
    private final Gson gson;

    public SharedViewModel(@NonNull Application application) {
        super(application);
        sharedPreferences = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new GsonBuilder().registerTypeAdapter(Uri.class, new UriTypeAdapter()).create();
    }

    public void initUserKeys() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String uid = currentUser.getUid();
            keyUserVideos = "user_videos_" + uid;
            keyUsername = "username_" + uid;
            keyProfileImageUri = "profile_image_uri_" + uid;
            keyBio = "bio_" + uid;

            loadPlaylistFromLocal();
            loadProfileFromLocal();
        } else {
            playlist.setValue(new ArrayList<>());
        }
    }

    // --- LiveData Getters ---
    public LiveData<List<VideoItem>> getPlaylist() { return playlist; }
    public LiveData<String> getUsername() { return username; }
    public LiveData<String> getBio() { return bio; }
    public LiveData<Uri> getProfileImageUri() { return profileImageUri; }
    public LiveData<VideoItem> getNavigateToVideo() { return navigateToVideo; }

    // --- Navigation Methods ---
    public void selectVideoForNavigation(VideoItem video) { navigateToVideo.setValue(video); }
    public void doneNavigating() { navigateToVideo.setValue(null); }

    // --- Profile Management (Local) ---
    private void loadProfileFromLocal() {
        if (keyUsername == null) return;
        String savedUsername = sharedPreferences.getString(keyUsername, "@NewUser");
        String savedBio = sharedPreferences.getString(keyBio, "Chào mừng bạn!");
        String savedImageUri = sharedPreferences.getString(keyProfileImageUri, null);

        username.setValue(savedUsername);
        bio.setValue(savedBio);
        if (savedImageUri != null) {
            profileImageUri.setValue(Uri.parse(savedImageUri));
        }
    }

    private void saveProfileToLocal() {
        if (keyUsername == null) return;
        sharedPreferences.edit()
                .putString(keyUsername, username.getValue())
                .putString(keyBio, bio.getValue())
                .putString(keyProfileImageUri, profileImageUri.getValue() != null ? profileImageUri.getValue().toString() : null)
                .apply();
    }

    public void updateProfile(String newUsername, String newBio, Uri newImageUri) {
        username.setValue(newUsername);
        bio.setValue(newBio);
        if (newImageUri != null) {
            profileImageUri.setValue(newImageUri);
        }
        saveProfileToLocal();
    }

    // --- Video Playlist Management (Local) ---
    private void loadPlaylistFromLocal() {
        List<VideoItem> userList = new ArrayList<>();
        if (keyUserVideos != null) {
            String json = sharedPreferences.getString(keyUserVideos, null);
            if (json != null) {
                try {
                    Type type = new TypeToken<ArrayList<VideoItem>>() {}.getType();
                    List<VideoItem> savedUserVideos = gson.fromJson(json, type);
                    if (savedUserVideos != null) {
                        for (VideoItem item : savedUserVideos) {
                            if (isUriAccessible(item.getUri())) {
                                userList.add(item);
                            }
                        }
                    }
                } catch (JsonSyntaxException e) {
                    Log.e("SharedViewModel", "Error parsing playlist", e);
                    sharedPreferences.edit().remove(keyUserVideos).apply();
                }
            }
        }
        playlist.setValue(userList);
    }

    private void savePlaylistToLocal() {
        if (keyUserVideos == null) return;
        List<VideoItem> currentList = playlist.getValue();
        if (currentList == null) return;

        String json = gson.toJson(currentList);
        sharedPreferences.edit().putString(keyUserVideos, json).apply();
    }

    public void addVideo(VideoItem videoItem) {
        List<VideoItem> currentList = playlist.getValue();
        List<VideoItem> newList = (currentList != null) ? new ArrayList<>(currentList) : new ArrayList<>();
        newList.add(0, videoItem);
        playlist.setValue(newList);
        savePlaylistToLocal();
    }

    public void addComment(VideoItem videoToUpdate, CommentItem newComment) {
        List<VideoItem> currentList = playlist.getValue();
        if (currentList != null && videoToUpdate != null) {
            for (VideoItem item : currentList) {
                if (Objects.equals(item.getUri(), videoToUpdate.getUri())) {
                    item.addComment(newComment);
                    break;
                }
            }
            playlist.setValue(new ArrayList<>(currentList));
            savePlaylistToLocal();
        }
    }

    public void toggleLikeStatus(VideoItem videoToToggle) {
        List<VideoItem> currentList = playlist.getValue();
        if (currentList != null && videoToToggle != null) {
            for (VideoItem item : currentList) {
                if (Objects.equals(item.getUri(), videoToToggle.getUri())) {
                    if (item.isLiked()) {
                        item.setLikeCount(item.getLikeCount() - 1);
                        item.setLiked(false);
                    } else {
                        item.setLikeCount(item.getLikeCount() + 1);
                        item.setLiked(true);
                    }
                    break;
                }
            }
            playlist.setValue(new ArrayList<>(currentList));
            savePlaylistToLocal();
        }
    }

    // ** THE FINAL FIX IS HERE **
    public void updateVideoTitle(VideoItem videoToUpdate, String newTitle) {
        List<VideoItem> currentList = playlist.getValue();
        if (currentList != null && videoToUpdate != null) {
            for (VideoItem item : currentList) {
                if (Objects.equals(item.getUri(), videoToUpdate.getUri())) {
                    item.setName(newTitle);
                    break;
                }
            }
            playlist.setValue(new ArrayList<>(currentList));
            savePlaylistToLocal();
        }
    }

    private boolean isUriAccessible(Uri uri) {
        try (InputStream inputStream = getApplication().getContentResolver().openInputStream(uri)) {
            return inputStream != null;
        } catch (Exception e) {
            return false;
        }
    }
}
