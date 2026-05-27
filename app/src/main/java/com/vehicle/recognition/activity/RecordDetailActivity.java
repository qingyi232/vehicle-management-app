package com.vehicle.recognition.activity;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.vehicle.recognition.R;
import com.vehicle.recognition.api.RetrofitClient;
import com.vehicle.recognition.model.ApiResponse;
import com.vehicle.recognition.model.RecordItem;
import com.vehicle.recognition.utils.ToastUtils;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecordDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_record_detail);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        int recordId = getIntent().getIntExtra("record_id", -1);
        if (recordId > 0) loadDetail(recordId);
    }

    private void loadDetail(int recordId) {
        RetrofitClient.getApiService().getRecordDetail(recordId).enqueue(new Callback<ApiResponse<RecordItem>>() {
            @Override
            public void onResponse(Call<ApiResponse<RecordItem>> call, Response<ApiResponse<RecordItem>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    showDetail(response.body().getData());
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<RecordItem>> call, Throwable t) {
                ToastUtils.show(RecordDetailActivity.this, "加载失败");
            }
        });
    }

    private void showDetail(RecordItem item) {
        ((TextView) findViewById(R.id.tv_title)).setText(item.getTypeName());
        ((TextView) findViewById(R.id.tv_type_tag)).setText(item.getTypeName());
        ((TextView) findViewById(R.id.tv_time)).setText(item.getCreatedAt() != null ? item.getCreatedAt() : "");

        ImageView ivImage = findViewById(R.id.iv_image);
        String url = com.vehicle.recognition.utils.UrlUtils.fullUrl(item.getImageUrl());
        if (url != null && !url.isEmpty()) {
            Glide.with(this).load(url).into(ivImage);
        }

        // 基本信息
        LinearLayout layoutBasic = findViewById(R.id.layout_basic);
        if (item.getPlateNumber() != null && !item.getPlateNumber().isEmpty())
            addRow(layoutBasic, "车牌号码", item.getPlateNumber());
        if (item.getBrand() != null && !item.getBrand().isEmpty())
            addRow(layoutBasic, "品牌", item.getBrand());
        if (item.getVehicleType() != null && !item.getVehicleType().isEmpty())
            addRow(layoutBasic, "车辆类型", item.getVehicleType());
        if (item.getVinCode() != null && !item.getVinCode().isEmpty())
            addRow(layoutBasic, "VIN码", item.getVinCode());
        if (item.getOwnerName() != null && !item.getOwnerName().isEmpty())
            addRow(layoutBasic, "车主", item.getOwnerName());
        if (item.getRegisterDate() != null && !item.getRegisterDate().isEmpty())
            addRow(layoutBasic, "注册日期", item.getRegisterDate());

        // 详细识别结果
        LinearLayout layoutResult = findViewById(R.id.layout_result);
        Map<String, Object> result = item.getResultJson();
        if (result != null) {
            for (Map.Entry<String, Object> entry : result.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue() != null ? entry.getValue().toString() : "";
                if (key.equals("confidence") && !value.isEmpty()) {
                    try {
                        value = String.format("%.1f%%", Double.parseDouble(value) * 100);
                    } catch (Exception ignored) {}
                }
                addRow(layoutResult, translateKey(key), value);
            }
        }

        // 删除按钮
        findViewById(R.id.btn_delete).setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("删除记录")
                    .setMessage("确定要删除这条识别记录吗？")
                    .setPositiveButton("删除", (d, w) -> {
                        RetrofitClient.getApiService().deleteRecord(item.getId()).enqueue(new Callback<ApiResponse<Void>>() {
                            @Override
                            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                                    ToastUtils.show(RecordDetailActivity.this, "删除成功");
                                    finish();
                                }
                            }
                            @Override
                            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                                ToastUtils.show(RecordDetailActivity.this, "删除失败");
                            }
                        });
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });
    }

    private String translateKey(String key) {
        switch (key) {
            case "plate_number": return "车牌号码";
            case "plate_color": return "车牌颜色";
            case "confidence": return "置信度";
            case "brand": return "品牌";
            case "model": return "车型";
            case "vehicle_type": return "车辆类型";
            case "year": return "年款";
            case "vin_code": return "VIN码";
            case "vin": return "车辆识别代号";
            case "owner": return "车主";
            case "register_date": return "注册日期";
            case "issue_date": return "发证日期";
            case "engine_number": return "发动机号码";
            default: return key;
        }
    }

    private void addRow(LinearLayout parent, String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 10, 0, 10);

        TextView tvLabel = new TextView(this);
        tvLabel.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        tvLabel.setText(label);
        tvLabel.setTextColor(getResources().getColor(R.color.text_secondary));
        tvLabel.setTextSize(14);

        TextView tvValue = new TextView(this);
        tvValue.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2));
        tvValue.setText(value);
        tvValue.setTextColor(getResources().getColor(R.color.text_primary));
        tvValue.setTextSize(14);
        tvValue.setGravity(Gravity.END);

        row.addView(tvLabel);
        row.addView(tvValue);
        parent.addView(row);
    }
}
