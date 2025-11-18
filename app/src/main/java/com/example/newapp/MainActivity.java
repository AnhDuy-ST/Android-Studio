package com.example.newapp;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_STORAGE = 1;
    private static final String PREFS_NAME = "MyPrefsFile";

    RadioGroup rgOptions;
    RadioButton rbNho, rbVua, rbTo;
    EditText edtTongSoBai, edtTenTep, edtNoiDung1, edtNoiDung2, edtNoiDung3;
    Button btnDocLai, btnLuuVao, btnTaoMoi; // Thêm nút Tạo mới

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.baitapp);

        anhXa();
        checkAndRequestPermissions();

        btnLuuVao.setOnClickListener(v -> luuVao());
        btnDocLai.setOnClickListener(v -> docLai());
        btnTaoMoi.setOnClickListener(v -> taoMoi()); // Thêm sự kiện cho nút Tạo mới
    }

    private void anhXa() {
        rgOptions = findViewById(R.id.rgOptions);
        rbNho = findViewById(R.id.rbNho);
        rbVua = findViewById(R.id.rbVua);
        rbTo = findViewById(R.id.rbTo);
        edtTongSoBai = findViewById(R.id.edtTongSoBai);
        edtTenTep = findViewById(R.id.edtTenTep);
        edtNoiDung1 = findViewById(R.id.edtNoiDung1);
        edtNoiDung2 = findViewById(R.id.edtNoiDung2);
        edtNoiDung3 = findViewById(R.id.edtNoiDung3);
        btnDocLai = findViewById(R.id.btnDocLai);
        btnLuuVao = findViewById(R.id.btnLuuVao);
        btnTaoMoi = findViewById(R.id.btnTaoMoi); // Ánh xạ nút Tạo mới
    }
    
    private void taoMoi() {
        rgOptions.clearCheck();
        edtTongSoBai.setText("");
        edtTenTep.setText("");
        edtNoiDung1.setText("");
        edtNoiDung2.setText("");
        edtNoiDung3.setText("");
        Toast.makeText(this, "Đã xóa trắng, sẵn sàng tạo mới!", Toast.LENGTH_SHORT).show();
    }

    private void luuVao() {
        // 1. Lưu vào SharedPreferences
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putInt("option_id", rgOptions.getCheckedRadioButtonId());
        editor.putString("tong_so_bai", edtTongSoBai.getText().toString());
        editor.putString("ten_tep", edtTenTep.getText().toString());
        editor.apply();

        // 2. Lưu vào file text trong thư mục Download
        saveToFile();
    }

    private void saveToFile() {
        String tenTep = edtTenTep.getText().toString().trim();
        if (tenTep.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên tệp", Toast.LENGTH_SHORT).show();
            return;
        }

        String noiDung = edtNoiDung1.getText().toString() + "\n" +
                         edtNoiDung2.getText().toString() + "\n" +
                         edtNoiDung3.getText().toString();

        try {
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            File file = new File(downloadsDir, tenTep + ".txt");

            FileOutputStream fos = new FileOutputStream(file);
            fos.write(noiDung.getBytes());
            fos.close();

            Toast.makeText(this, "Đã lưu thành công vào " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi khi lưu file!", Toast.LENGTH_SHORT).show();
        }
    }

    private void docLai() {
        // 1. Đọc từ SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        int optionId = prefs.getInt("option_id", -1);
        String tongSoBai = prefs.getString("tong_so_bai", "");
        String tenTep = prefs.getString("ten_tep", "");

        if (optionId != -1) {
            rgOptions.check(optionId);
        }
        edtTongSoBai.setText(tongSoBai);
        edtTenTep.setText(tenTep);

        // 2. Đọc từ file text
        readFromFile(tenTep);
    }

    private void readFromFile(String tenTep) {
        if (tenTep.isEmpty()) {
            // Không thông báo lỗi nếu chỉ nhấn đọc lại mà chưa lưu gì
            return;
        }

        try {
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            File file = new File(downloadsDir, tenTep + ".txt");

            FileInputStream fis = new FileInputStream(file);
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));

            edtNoiDung1.setText(reader.readLine());
            edtNoiDung2.setText(reader.readLine());
            edtNoiDung3.setText(reader.readLine());

            reader.close();
            fis.close();

            Toast.makeText(this, "Đã đọc lại dữ liệu thành công", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi khi đọc file!", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void checkAndRequestPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_CODE_STORAGE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Đã cấp quyền truy cập bộ nhớ!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Ứng dụng cần quyền để lưu file!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
