package com.vehicle.recognition.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.vehicle.recognition.R;
import com.vehicle.recognition.api.RetrofitClient;
import com.vehicle.recognition.model.RecordItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RecordAdapter extends RecyclerView.Adapter<RecordAdapter.ViewHolder> {

    private List<RecordItem> records = new ArrayList<>();
    private OnItemClickListener listener;
    private OnItemLongClickListener longClickListener;

    public interface OnItemClickListener {
        void onItemClick(RecordItem item);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(RecordItem item, int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.longClickListener = listener;
    }

    public void setData(List<RecordItem> data) {
        this.records = data != null ? data : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void removeItem(int position) {
        if (position >= 0 && position < records.size()) {
            records.remove(position);
            notifyItemRemoved(position);
        }
    }

    public void addData(List<RecordItem> data) {
        if (data != null && !data.isEmpty()) {
            int start = records.size();
            records.addAll(data);
            notifyItemRangeInserted(start, data.size());
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_record, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecordItem item = records.get(position);

        holder.tvType.setText(item.getTypeName());
        holder.tvSummary.setText(item.getSummary().trim());
        holder.tvTime.setText(item.getCreatedAt() != null ? item.getCreatedAt().substring(0, Math.min(10, item.getCreatedAt().length())) : "");

        // 设置类型标签背景色
        int tagBg;
        switch (item.getType()) {
            case "plate": tagBg = R.drawable.bg_tag_plate; break;
            case "vehicle": tagBg = R.drawable.bg_tag_vehicle; break;
            case "vin": tagBg = R.drawable.bg_tag_vin; break;
            case "license": tagBg = R.drawable.bg_tag_license; break;
            default: tagBg = R.drawable.bg_tag_green; break;
        }
        holder.tvType.setBackgroundResource(tagBg);

        // 详细信息
        String detail = buildDetail(item);
        holder.tvDetail.setText(detail);

        // 加载图片
        String imageUrl = item.getImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            if (imageUrl.startsWith("/")) {
                imageUrl = com.vehicle.recognition.utils.UrlUtils.fullUrl(imageUrl);
            }
            Glide.with(holder.itemView.getContext())
                    .load(imageUrl)
                    .centerCrop()
                    .placeholder(R.drawable.bg_input)
                    .into(holder.ivImage);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(item);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onItemLongClick(item, holder.getAdapterPosition());
                return true;
            }
            return false;
        });
    }

    private String buildDetail(RecordItem item) {
        Map<String, Object> result = item.getResultJson();
        if (result == null) return "";

        switch (item.getType()) {
            case "plate":
                String color = result.get("plate_color") != null ? result.get("plate_color").toString() : "";
                Object conf = result.get("confidence");
                String confStr = conf != null ? String.format("%.0f%%", Double.parseDouble(conf.toString()) * 100) : "";
                return color + (color.isEmpty() ? "" : " · ") + "置信度 " + confStr;
            case "vehicle":
                String model = result.get("model") != null ? result.get("model").toString() : "";
                return model;
            case "vin":
                return "VIN码识别";
            case "license":
                String owner = result.get("owner") != null ? result.get("owner").toString() : "";
                return owner.isEmpty() ? "行驶证识别" : "车主: " + owner;
            default:
                return "";
        }
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvType, tvSummary, tvDetail, tvTime;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_image);
            tvType = itemView.findViewById(R.id.tv_type);
            tvSummary = itemView.findViewById(R.id.tv_summary);
            tvDetail = itemView.findViewById(R.id.tv_detail);
            tvTime = itemView.findViewById(R.id.tv_time);
        }
    }
}
