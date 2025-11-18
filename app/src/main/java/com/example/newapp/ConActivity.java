package com.example.newapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class ConActivity extends AppCompatActivity {

    TextView txtTongTien;
    EditText edtTienTieu, edtLyDoTieuTien;
    Button btnGuiCha;

    int tongTien = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_con);

        // Ánh xạ
        txtTongTien = findViewById(R.id.txtTongTien);
        edtTienTieu = findViewById(R.id.edtTienTieu);
        edtLyDoTieuTien = findViewById(R.id.edtLyDoTieuTien);
        btnGuiCha = findViewById(R.id.btnGuiCha);

        // 1. Nhận dữ liệu từ Cha Activity
        Intent intent = getIntent();
        int so1 = intent.getIntExtra("so1", 0);
        int so2 = intent.getIntExtra("so2", 0);

        // 2. Tính tổng và hiển thị
        tongTien = so1 + so2;
        txtTongTien.setText("Tổng tiền nhận được: " + tongTien);

        // 3. Xử lý nút "Gửi Cha"
        btnGuiCha.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String tienTieuStr = edtTienTieu.getText().toString();
                String lyDo = edtLyDoTieuTien.getText().toString();

                if (tienTieuStr.isEmpty() || lyDo.isEmpty()) {
                    Toast.makeText(ConActivity.this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
                    return;
                }

                int tienTieu = Integer.parseInt(tienTieuStr);
                int tienConLai = tongTien - tienTieu;

                // Tạo intent để gửi kết quả về
                Intent resultIntent = new Intent();
                resultIntent.putExtra("tienConLai", tienConLai);
                resultIntent.putExtra("lyDo", lyDo);
                setResult(RESULT_OK, resultIntent);
                finish(); // Đóng màn hình con và quay về màn hình cha
            }
        });
    }

    // ** Animation removed **
}
