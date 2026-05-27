package com.vehicle.recognition.adapter;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.vehicle.recognition.R;
import com.vehicle.recognition.model.EntryRecord;

import java.util.ArrayList;
import java.util.List;

public class EntryAdapter extends RecyclerView.Adapter<EntryAdapter.ViewHolder> {

    private List<EntryRecord> records = new ArrayList<>();
    private OnExitClickListener exitListener;
    private OnDeleteClickListener deleteListener;

    public interface OnExitClickListener {
        void onExitClick(EntryRecord record, int position);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(EntryRecord record, int position);
    }

    public void setOnExitClickListener(OnExitClickListener l) { this.exitListener = l; }
    public void setOnDeleteClickListener(OnDeleteClickListener l) { this.deleteListener = l; }

    public void setData(List<EntryRecord> data) {
        this.records = data != null ? data : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_entry, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EntryRecord item = records.get(position);

        holder.tvPlate.setText(item.getPlateNumber());
        holder.tvLocation.setText("📍 " + item.getLocation());

        // 状态标签
        if (item.isIn()) {
            holder.tvStatus.setText("在场");
            holder.tvStatus.setTextColor(Color.WHITE);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.parseColor("#4CAF50"));
            bg.setCornerRadius(20);
            holder.tvStatus.setBackground(bg);
        } else {
            holder.tvStatus.setText("已出场");
            holder.tvStatus.setTextColor(Color.WHITE);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.parseColor("#9E9E9E"));
            bg.setCornerRadius(20);
            holder.tvStatus.setBackground(bg);
        }

        // 时间
        String timeText = "入场: " + (item.getEntryTime() != null ? item.getEntryTime() : "");
        if (item.getExitTime() != null && !item.getExitTime().isEmpty() && !"null".equals(item.getExitTime())) {
            timeText += "\n出场: " + item.getExitTime();
        }
        holder.tvTime.setText(timeText);

        // 图片
        String imageUrl = item.getImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(imageUrl)
                    .centerCrop()
                    .into(holder.ivImage);
        }

        // 长按删除
        holder.itemView.setOnLongClickListener(v -> {
            if (deleteListener != null) deleteListener.onDeleteClick(item, position);
            return true;
        });

        // 点击在场记录 -> 出场
        holder.itemView.setOnClickListener(v -> {
            if (item.isIn() && exitListener != null) {
                exitListener.onExitClick(item, position);
            }
        });
    }

    @Override
    public int getItemCount() { return records.size(); }

    public void removeItem(int position) {
        if (position >= 0 && position < records.size()) {
            records.remove(position);
            notifyItemRemoved(position);
        }
    }

    public void updateItem(int position, EntryRecord record) {
        if (position >= 0 && position < records.size()) {
            records.set(position, record);
            notifyItemChanged(position);
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvPlate, tvStatus, tvLocation, tvTime;

        ViewHolder(View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_entry_image);
            tvPlate = itemView.findViewById(R.id.tv_entry_plate);
            tvStatus = itemView.findViewById(R.id.tv_entry_status);
            tvLocation = itemView.findViewById(R.id.tv_entry_location);
            tvTime = itemView.findViewById(R.id.tv_entry_time);
        }
    }
}
