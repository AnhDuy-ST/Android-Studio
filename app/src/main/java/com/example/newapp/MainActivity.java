package com.example.newapp;

import android.content.DialogInterface;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    ListView lvCongViec;
    ArrayList<CongViec> congViecList;
    CongViecAdapter adapter;
    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.baitapp);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        lvCongViec = findViewById(R.id.lvCongViec);
        congViecList = new ArrayList<>();
        adapter = new CongViecAdapter(this, R.layout.congviec_item, congViecList);
        lvCongViec.setAdapter(adapter);

        databaseHelper = new DatabaseHelper(this);

        loadData();
    }

    private void loadData() {
        congViecList.clear();
        Cursor data = databaseHelper.getAllCongViec();
        while (data.moveToNext()) {
            int id = data.getInt(0);
            String ten = data.getString(1);
            congViecList.add(new CongViec(id, ten));
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menu_them) {
            showMaterialDialog(null, -1);
        }
        return super.onOptionsItemSelected(item);
    }

    // Hiển thị dialog để sửa công việc (được gọi từ Adapter)
    public void showDialogSuaCongViec(String tenCu, int id) {
        showMaterialDialog(tenCu, id);
    }

    // Phương thức chung để hiển thị dialog Thêm hoặc Sửa
    private void showMaterialDialog(final String tenCu, final int id) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View view = inflater.inflate(R.layout.dialog_them_congviec, null);
        final TextInputLayout tilTenCongViec = view.findViewById(R.id.tilTenCongViec);
        final TextInputEditText edtTenCongViec = view.findViewById(R.id.edtTenCongViecDialog);

        String dialogTitle = (tenCu == null) ? "Thêm công việc" : "Cập nhật công việc";
        String positiveButtonText = (tenCu == null) ? "Thêm" : "Cập nhật";

        if (tenCu != null) {
            edtTenCongViec.setText(tenCu);
        }

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        builder.setTitle(dialogTitle);
        builder.setView(view);
        builder.setPositiveButton(positiveButtonText, (dialog, which) -> {
            String tenMoi = edtTenCongViec.getText().toString().trim();
            if (TextUtils.isEmpty(tenMoi)) {
                // Không cần làm gì ở đây vì listener bên dưới sẽ xử lý
            } else {
                if (id == -1) { // Thêm mới
                    databaseHelper.themCongViec(tenMoi);
                    Toast.makeText(this, "Đã thêm", Toast.LENGTH_SHORT).show();
                } else { // Cập nhật
                    databaseHelper.suaCongViec(id, tenMoi);
                    Toast.makeText(this, "Đã cập nhật", Toast.LENGTH_SHORT).show();
                }
                loadData();
            }
        });
        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        // Ghi đè listener của nút Positive để ngăn dialog đóng khi có lỗi
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String tenMoi = edtTenCongViec.getText().toString().trim();
            if (TextUtils.isEmpty(tenMoi)) {
                tilTenCongViec.setError("Tên công việc không được để trống");
            } else {
                tilTenCongViec.setError(null); // Xóa lỗi nếu có
                if (id == -1) {
                    databaseHelper.themCongViec(tenMoi);
                    Toast.makeText(this, "Đã thêm", Toast.LENGTH_SHORT).show();
                } else {
                    databaseHelper.suaCongViec(id, tenMoi);
                    Toast.makeText(this, "Đã cập nhật", Toast.LENGTH_SHORT).show();
                }
                loadData();
                dialog.dismiss(); // Chỉ đóng dialog khi thành công
            }
        });
    }


    public void showDialogXoaCongViec(String tenCongViec, int id) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Xóa công việc")
                .setMessage("Bạn có chắc chắn muốn xóa công việc '" + tenCongViec + "'?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    databaseHelper.xoaCongViec(id);
                    Toast.makeText(this, "Đã xóa", Toast.LENGTH_SHORT).show();
                    loadData();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
