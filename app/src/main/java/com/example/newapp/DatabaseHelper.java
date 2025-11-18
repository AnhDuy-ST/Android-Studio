package com.example.newapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "GhiChu.db";
    private static final String TABLE_NAME = "CongViec";
    private static final String COL_ID = "Id";
    private static final String COL_TEN = "TenCongViec";

    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TEN + " VARCHAR(200)) ";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // Thêm một công việc
    public boolean themCongViec(String tenCV) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_TEN, tenCV);

        long result = db.insert(TABLE_NAME, null, contentValues);
        return result != -1; // nếu result = -1 là lỗi
    }

    // Lấy tất cả công việc
    public Cursor getAllCongViec() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME, null);
    }

    // Cập nhật công việc
    public boolean suaCongViec(int id, String tenMoi) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_TEN, tenMoi);
        int update = db.update(TABLE_NAME, contentValues, COL_ID + " = ?", new String[]{String.valueOf(id)});
        return update > 0;
    }

    // Xóa công việc
    public boolean xoaCongViec(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int delete = db.delete(TABLE_NAME, COL_ID + " = ?", new String[]{String.valueOf(id)});
        return delete > 0;
    }
}
