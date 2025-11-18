package com.example.newapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    private ProgressBar progressBar;
    private TextView percentageText;
    private int progressStatus = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        progressBar = findViewById(R.id.loading_progress_bar);
        percentageText = findViewById(R.id.loading_percentage_text);

        // Start the loading simulation
        new Thread(() -> {
            while (progressStatus < 100) {
                progressStatus += 1;
                // Update the progress bar and percentage text
                handler.post(() -> {
                    progressBar.setProgress(progressStatus);
                    String text = progressStatus + "%";
                    percentageText.setText(text);
                });
                try {
                    // Simulate some work being done
                    Thread.sleep(25);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            // After loading is complete, check for login and navigate
            handler.post(this::navigateToNextScreen);
        }).start();
    }

    private void navigateToNextScreen() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            // User is signed in, go to MainActivity
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
        } else {
            // No user is signed in, go to LoginActivity
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
        }
        finish(); // Close the splash activity
    }
}
