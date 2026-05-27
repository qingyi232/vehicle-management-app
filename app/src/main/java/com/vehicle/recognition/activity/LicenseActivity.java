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

public class LicenseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        ((TextView) findViewById(R.id.tv_title)).setText("行驶证识别结果");
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_done).setOnClickListener(v -> finish());

        int recordId = getIntent().getIntExtra("record_id", -1);
        if (recordId > 0) loadResult(recordId);
    }

    private void loadResult(int recordId) {
        RetrofitClient.getApiService().getRecordDetail(recordId).enqueue(new Callback<ApiResponse<RecordItem>>() {
            @Override
            public void onResponse(Call<ApiResponse<RecordItem>> call, Response<ApiResponse<RecordItem>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    showResult(response.body().getData());
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<RecordItem>> call, Throwable t) {
                ToastUtils.show(LicenseActivity.this, "加载失败");
            }
        });
    }

    private void showResult(RecordItem item) {
        ImageView ivImage = findViewById(R.id.iv_image);
        String url = com.vehicle.recognition.utils.UrlUtils.fullUrl(item.getImageUrl());
        Glide.with(this).load(url).into(ivImage);

        LinearLayout layout = findViewById(R.id.layout_result);
        Map<String, Object> result = item.getResultJson();
        if (result == null) return;

        addRow(layout, "车牌号码", result.get("plate_number") != null ? result.get("plate_number").toString() : "未识别");
        addRow(layout, "车辆类型", result.get("vehicle_type") != null ? result.get("vehicle_type").toString() : "未识别");
        addRow(layout, "车主姓名", result.get("owner") != null ? result.get("owner").toString() : "未识别");
        addRow(layout, "品牌型号", result.get("model") != null ? result.get("model").toString() : "未识别");
        addRow(layout, "注册日期", result.get("register_date") != null ? result.get("register_date").toString() : "未识别");
        addRow(layout, "发证日期", result.get("issue_date") != null ? result.get("issue_date").toString() : "未识别");
        addRow(layout, "车辆识别代号", result.get("vin") != null ? result.get("vin").toString() : "未识别");
        addRow(layout, "发动机号码", result.get("engine_number") != null ? result.get("engine_number").toString() : "未识别");
        Object conf = result.get("confidence");
        if (conf != null) {
            addRow(layout, "置信度", String.format("%.1f%%", Double.parseDouble(conf.toString()) * 100));
        }
    }

    private void addRow(LinearLayout parent, String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 12, 0, 12);

        TextView tvLabel = new TextView(this);
        tvLabel.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        tvLabel.setText(label);
        tvLabel.setTextColor(getResources().getColor(R.color.text_secondary));
        tvLabel.setTextSize(14);

        TextView tvValue = new TextView(this);
        tvValue.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2));
        tvValue.setText(value);
        tvValue.setTextColor(getResources().getColor(R.color.text_primary));
        tvValue.setTextSize(15);
        tvValue.setGravity(Gravity.END);

        row.addView(tvLabel);
        row.addView(tvValue);
        parent.addView(row);
    }
}
