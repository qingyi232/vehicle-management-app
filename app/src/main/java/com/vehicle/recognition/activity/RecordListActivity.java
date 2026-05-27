package com.vehicle.recognition.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.vehicle.recognition.R;
import com.vehicle.recognition.adapter.RecordAdapter;
import com.vehicle.recognition.api.RetrofitClient;
import com.vehicle.recognition.model.ApiResponse;
import com.vehicle.recognition.model.RecordListData;
import com.vehicle.recognition.utils.SpUtils;
import com.vehicle.recognition.utils.ToastUtils;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecordListActivity extends AppCompatActivity {

    private RecordAdapter adapter;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_record_list);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        etSearch = findViewById(R.id.et_search);
        RecyclerView rv = findViewById(R.id.rv_records);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecordAdapter();
        adapter.setOnItemClickListener(item -> {
            Intent intent = new Intent(this, RecordDetailActivity.class);
            intent.putExtra("record_id", item.getId());
            startActivity(intent);
        });
        adapter.setOnItemLongClickListener((item, pos) -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("删除记录")
                    .setMessage("确定要删除这条识别记录吗？")
                    .setPositiveButton("删除", (d, w) -> {
                        RetrofitClient.getApiService().deleteRecord(item.getId()).enqueue(new Callback<ApiResponse<Void>>() {
                            @Override
                            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                                    ToastUtils.show(RecordListActivity.this, "删除成功");
                                    adapter.removeItem(pos);
                                }
                            }
                            @Override
                            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {}
                        });
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });
        rv.setAdapter(adapter);

        findViewById(R.id.btn_search).setOnClickListener(v -> loadRecords());
        loadRecords();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecords();
    }

    private void loadRecords() {
        int userId = SpUtils.getUserId(this);
        String keyword = etSearch.getText().toString().trim();

        RetrofitClient.getApiService().getRecords(userId, keyword, "", 1, 100).enqueue(new Callback<ApiResponse<RecordListData>>() {
            @Override
            public void onResponse(Call<ApiResponse<RecordListData>> call, Response<ApiResponse<RecordListData>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    adapter.setData(response.body().getData().getRecords());
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<RecordListData>> call, Throwable t) {
                ToastUtils.show(RecordListActivity.this, "加载失败");
            }
        });
    }
}
