package com.vehicle.recognition.activity;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.vehicle.recognition.R;
import com.vehicle.recognition.adapter.EntryAdapter;
import com.vehicle.recognition.api.RetrofitClient;
import com.vehicle.recognition.model.*;
import com.vehicle.recognition.utils.SpUtils;
import com.vehicle.recognition.utils.ToastUtils;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EntryRecordsActivity extends AppCompatActivity {

    private EntryAdapter adapter;
    private String currentStatus = "";
    private TextView tabAll, tabIn, tabOut;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_entry_records);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.rv_entries);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EntryAdapter();
        adapter.setOnExitClickListener((record, pos) -> {
            new AlertDialog.Builder(this)
                    .setTitle("确认出场")
                    .setMessage(record.getPlateNumber() + " 确认出场？")
                    .setPositiveButton("确认", (d, w) -> exitVehicle(record.getId(), pos))
                    .setNegativeButton("取消", null)
                    .show();
        });
        adapter.setOnDeleteClickListener((record, pos) -> {
            new AlertDialog.Builder(this)
                    .setTitle("删除记录")
                    .setMessage("确定删除此出入记录？")
                    .setPositiveButton("删除", (d, w) -> deleteEntry(record.getId(), pos))
                    .setNegativeButton("取消", null)
                    .show();
        });
        rv.setAdapter(adapter);

        // 筛选标签
        tabAll = findViewById(R.id.tab_entry_all);
        tabIn = findViewById(R.id.tab_entry_in);
        tabOut = findViewById(R.id.tab_entry_out);

        View.OnClickListener tabClick = v -> {
            resetTabs();
            ((TextView) v).setBackgroundResource(R.drawable.bg_button_green);
            ((TextView) v).setTextColor(getResources().getColor(R.color.white));

            if (v.getId() == R.id.tab_entry_all) currentStatus = "";
            else if (v.getId() == R.id.tab_entry_in) currentStatus = "in";
            else if (v.getId() == R.id.tab_entry_out) currentStatus = "out";

            loadEntries();
        };
        tabAll.setOnClickListener(tabClick);
        tabIn.setOnClickListener(tabClick);
        tabOut.setOnClickListener(tabClick);

        // 添加入场
        findViewById(R.id.btn_add_entry).setOnClickListener(v -> showAddDialog());

        loadEntries();
    }

    private void resetTabs() {
        tabAll.setBackgroundResource(R.drawable.bg_button_outline);
        tabAll.setTextColor(getResources().getColor(R.color.primary));
        tabIn.setBackgroundResource(R.drawable.bg_button_outline);
        tabIn.setTextColor(getResources().getColor(R.color.primary));
        tabOut.setBackgroundResource(R.drawable.bg_button_outline);
        tabOut.setTextColor(getResources().getColor(R.color.primary));
    }

    private void loadEntries() {
        int userId = SpUtils.getUserId(this);
        RetrofitClient.getApiService().getEntryRecords(userId, currentStatus, 1, 50)
                .enqueue(new Callback<ApiResponse<EntryListData>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<EntryListData>> call, Response<ApiResponse<EntryListData>> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            EntryListData data = response.body().getData();
                            if (data.getRecords() != null && !data.getRecords().isEmpty()) {
                                adapter.setData(data.getRecords());
                                findViewById(R.id.tv_empty_entries).setVisibility(View.GONE);
                                findViewById(R.id.rv_entries).setVisibility(View.VISIBLE);
                            } else {
                                adapter.setData(null);
                                findViewById(R.id.tv_empty_entries).setVisibility(View.VISIBLE);
                                findViewById(R.id.rv_entries).setVisibility(View.GONE);
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<EntryListData>> call, Throwable t) {
                        ToastUtils.show(EntryRecordsActivity.this, "加载失败");
                    }
                });
    }

    private void showAddDialog() {
        View dialogView = getLayoutInflater().inflate(android.R.layout.simple_list_item_1, null);
        // 简单输入框
        EditText etPlate = new EditText(this);
        etPlate.setHint("请输入车牌号，如：京A12345");
        etPlate.setPadding(40, 20, 40, 20);

        new AlertDialog.Builder(this)
                .setTitle("车辆入场登记")
                .setView(etPlate)
                .setPositiveButton("确认入场", (d, w) -> {
                    String plate = etPlate.getText().toString().trim();
                    if (plate.isEmpty()) {
                        ToastUtils.show(this, "请输入车牌号");
                        return;
                    }
                    createEntry(plate);
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void createEntry(String plateNumber) {
        int userId = SpUtils.getUserId(this);
        Map<String, Object> body = new HashMap<>();
        body.put("user_id", userId);
        body.put("plate_number", plateNumber);
        body.put("location", "主入口");

        RetrofitClient.getApiService().createEntryRecord(body)
                .enqueue(new Callback<ApiResponse<Map<String, Object>>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Map<String, Object>>> call, Response<ApiResponse<Map<String, Object>>> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            ToastUtils.show(EntryRecordsActivity.this, "入场记录已创建");
                            loadEntries();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<Map<String, Object>>> call, Throwable t) {
                        ToastUtils.show(EntryRecordsActivity.this, "创建失败");
                    }
                });
    }

    private void exitVehicle(int recordId, int position) {
        RetrofitClient.getApiService().exitRecord(recordId)
                .enqueue(new Callback<ApiResponse<EntryRecord>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<EntryRecord>> call, Response<ApiResponse<EntryRecord>> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            ToastUtils.show(EntryRecordsActivity.this, "出场成功");
                            loadEntries();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<EntryRecord>> call, Throwable t) {
                        ToastUtils.show(EntryRecordsActivity.this, "操作失败");
                    }
                });
    }

    private void deleteEntry(int recordId, int position) {
        RetrofitClient.getApiService().deleteEntryRecord(recordId)
                .enqueue(new Callback<ApiResponse<Void>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                        if (response.isSuccessful()) {
                            adapter.removeItem(position);
                            ToastUtils.show(EntryRecordsActivity.this, "已删除");
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                        ToastUtils.show(EntryRecordsActivity.this, "删除失败");
                    }
                });
    }
}
