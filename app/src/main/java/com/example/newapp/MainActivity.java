package com.example.newapp;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    TextView txtScoreOne, txtScoreTwo, txtScoreThree;
    SeekBar skOne, skTwo, skThree;
    ImageButton ibtnPlay;
    int scoreOne = 100;
    int scoreTwo = 100;
    int scoreThree = 100;
    
    MediaPlayer mediaPlayer; // Khai báo trình phát nhạc

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.baitapp);

        AnhXa();
        
        // --- Cấu hình nhạc nền ---
        // Đã kích hoạt nhạc nền
        mediaPlayer = MediaPlayer.create(this, R.raw.music);
        if (mediaPlayer != null) {
           mediaPlayer.setLooping(true); // Lặp lại nhạc
           mediaPlayer.start(); // Bắt đầu phát
        }

        // Khóa SeekBar không cho người dùng kéo
        skOne.setEnabled(false);
        skTwo.setEnabled(false);
        skThree.setEnabled(false);

        txtScoreOne.setText(scoreOne + "");
        txtScoreTwo.setText(scoreTwo + "");
        txtScoreThree.setText(scoreThree + "");

        // Xử lý sự kiện nút Play
        ibtnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Bắt đầu cuộc đua
                skOne.setProgress(0);
                skTwo.setProgress(0);
                skThree.setProgress(0);
                
                ibtnPlay.setEnabled(false); // Khóa nút play khi đang đua

                final CountDownTimer countDownTimer = new CountDownTimer(60000, 100) {
                    @Override
                    public void onTick(long millisUntilFinished) {
                        int number = 5; // Tốc độ tối đa mỗi lần nhảy
                        Random random = new Random();

                        int one = random.nextInt(number);
                        int two = random.nextInt(number);
                        int three = random.nextInt(number);

                        // Kiểm tra WINNER
                        if (skOne.getProgress() >= skOne.getMax()) {
                            this.cancel(); // Dừng timer
                            ibtnPlay.setVisibility(View.VISIBLE);
                            Toast.makeText(MainActivity.this, "Nhân vật 1 chiến thắng!", Toast.LENGTH_SHORT).show();
                            CapNhatDiem(1);
                            ibtnPlay.setEnabled(true);
                        } else if (skTwo.getProgress() >= skTwo.getMax()) {
                            this.cancel();
                            ibtnPlay.setVisibility(View.VISIBLE);
                            Toast.makeText(MainActivity.this, "Nhân vật 2 chiến thắng!", Toast.LENGTH_SHORT).show();
                            CapNhatDiem(2);
                            ibtnPlay.setEnabled(true);
                        } else if (skThree.getProgress() >= skThree.getMax()) {
                            this.cancel();
                            ibtnPlay.setVisibility(View.VISIBLE);
                            Toast.makeText(MainActivity.this, "Nhân vật 3 chiến thắng!", Toast.LENGTH_SHORT).show();
                            CapNhatDiem(3);
                            ibtnPlay.setEnabled(true);
                        }

                        skOne.setProgress(skOne.getProgress() + one);
                        skTwo.setProgress(skTwo.getProgress() + two);
                        skThree.setProgress(skThree.getProgress() + three);
                    }

                    @Override
                    public void onFinish() {
                        // Hết giờ mà chưa ai về đích
                        ibtnPlay.setEnabled(true);
                    }
                };

                countDownTimer.start();
            }
        });
    }

    private void CapNhatDiem(int winner) {
        if (winner == 1) {
            scoreOne += 10;
            scoreTwo -= 5;
            scoreThree -= 5;
        } else if (winner == 2) {
            scoreOne -= 5;
            scoreTwo += 10;
            scoreThree -= 5;
        } else if (winner == 3) {
            scoreOne -= 5;
            scoreTwo -= 5;
            scoreThree += 10;
        }
        
        // Cập nhật hiển thị
        txtScoreOne.setText(scoreOne + "");
        txtScoreTwo.setText(scoreTwo + "");
        txtScoreThree.setText(scoreThree + "");
    }

    private void AnhXa() {
        txtScoreOne = findViewById(R.id.txtScoreOne);
        txtScoreTwo = findViewById(R.id.txtScoreTwo);
        txtScoreThree = findViewById(R.id.txtScoreThree);
        skOne = findViewById(R.id.skOne);
        skTwo = findViewById(R.id.skTwo);
        skThree = findViewById(R.id.skThree);
        ibtnPlay = findViewById(R.id.ibtnPlay);
    }

    // Dừng nhạc khi thoát ứng dụng
    @Override
    protected void onStop() {
        super.onStop();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
