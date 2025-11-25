package com.example.newapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class CongViecAdapter extends BaseAdapter {

    private Context context; // Đổi thành Context chung
    private int layout;
    private List<CongViec> congViecList;

    public CongViecAdapter(Context context, int layout, List<CongViec> congViecList) {
        this.context = context;
        this.layout = layout;
        this.congViecList = congViecList;
    }

    @Override
    public int getCount() {
        return congViecList.size();
    }

    @Override
    public Object getItem(int position) {
        return null;
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    private static class ViewHolder {
        TextView txtTenCongViec;
        ImageView imgSua, imgXoa;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            holder = new ViewHolder();
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(layout, null);
            holder.txtTenCongViec = convertView.findViewById(R.id.txtTenCongViec);
            holder.imgSua = convertView.findViewById(R.id.imgSua);
            holder.imgXoa = convertView.findViewById(R.id.imgXoa);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        CongViec congViec = congViecList.get(position);

        holder.txtTenCongViec.setText(congViec.getTenCongViec());

        // Các chức năng này tạm thời bị vô hiệu hóa vì MainActivity hiện tại là Game Cuộc Đua
        // và không còn hỗ trợ các phương thức showDialog...
        
        holder.imgSua.setOnClickListener(v -> {
             Toast.makeText(context, "Chức năng này hiện không khả dụng trong chế độ Game", Toast.LENGTH_SHORT).show();
        });

        holder.imgXoa.setOnClickListener(v -> {
             Toast.makeText(context, "Chức năng này hiện không khả dụng trong chế độ Game", Toast.LENGTH_SHORT).show();
        });

        return convertView;
    }
}
