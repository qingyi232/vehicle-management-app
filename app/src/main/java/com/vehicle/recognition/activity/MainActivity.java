package com.vehicle.recognition.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.vehicle.recognition.R;
import com.vehicle.recognition.adapter.RecordAdapter;
import com.vehicle.recognition.api.RetrofitClient;
import com.vehicle.recognition.model.*;
import com.vehicle.recognition.utils.SpUtils;
import com.vehicle.recognition.utils.ToastUtils;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private FrameLayout fragmentContainer;
    private BottomNavigationView bottomNav;
    private View homeView, recognizeView, recordsView, profileView;
    private int currentTab = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fragmentContainer = findViewById(R.id.fragment_container);
        bottomNav = findViewById(R.id.bottom_nav);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) { showTab(0); return true; }
            if (id == R.id.nav_recognize) { showTab(1); return true; }
            if (id == R.id.nav_records) { showTab(2); return true; }
            if (id == R.id.nav_profile) { showTab(3); return true; }
            return false;
        });

        showTab(0);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentTab == 0) refreshHome();
        if (currentTab == 2) refreshRecords();
        if (currentTab == 3) refreshProfile();
    }

    private void showTab(int tab) {
        currentTab = tab;
        fragmentContainer.removeAllViews();
        switch (tab) {
            case 0: showHome(); break;
            case 1: showRecognize(); break;
            case 2: showRecords(); break;
            case 3: showProfile(); break;
        }
    }

    // ==================== 首页 ====================
    private void showHome() {
        homeView = LayoutInflater.from(this).inflate(R.layout.fragment_home, fragmentContainer, false);
        fragmentContainer.addView(homeView);

        User user = SpUtils.getUser(this);
        if (user != null) {
            TextView tvWelcome = homeView.findViewById(R.id.tv_welcome);
            tvWelcome.setText("你好，" + (user.getNickname() != null && !user.getNickname().isEmpty() ? user.getNickname() : user.getUsername()));

            CircleImageView ivAvatar = homeView.findViewById(R.id.iv_avatar);
            if (user.getAvatarUrl() != null && !user.getAvatarUrl().isEmpty()) {
                Glide.with(this).load(user.getAvatarUrl()).into(ivAvatar);
            }
        }

        // 快捷入口
        homeView.findViewById(R.id.btn_quick_plate).setOnClickListener(v -> {
            Intent intent = new Intent(this, ImportActivity.class);
            intent.putExtra("type", "plate");
            startActivity(intent);
        });
        homeView.findViewById(R.id.btn_quick_vehicle).setOnClickListener(v -> {
            Intent intent = new Intent(this, ImportActivity.class);
            intent.putExtra("type", "vehicle");
            startActivity(intent);
        });
        homeView.findViewById(R.id.btn_quick_vin).setOnClickListener(v -> {
            Intent intent = new Intent(this, ImportActivity.class);
            intent.putExtra("type", "vin");
            startActivity(intent);
        });
        homeView.findViewById(R.id.btn_quick_license).setOnClickListener(v -> {
            Intent intent = new Intent(this, ImportActivity.class);
            intent.putExtra("type", "license");
            startActivity(intent);
        });

        // 车辆出入记录入口
        homeView.findViewById(R.id.btn_entry_records).setOnClickListener(v -> {
            startActivity(new Intent(this, EntryRecordsActivity.class));
        });

        homeView.findViewById(R.id.tv_view_all).setOnClickListener(v -> {
            bottomNav.setSelectedItemId(R.id.nav_records);
        });

        refreshHome();
    }

    private void refreshHome() {
        if (homeView == null) return;
        int userId = SpUtils.getUserId(this);
        if (userId < 0) return;

        // 加载统计
        RetrofitClient.getApiService().getStatistics(userId).enqueue(new Callback<ApiResponse<Statistics>>() {
            @Override
            public void onResponse(Call<ApiResponse<Statistics>> call, Response<ApiResponse<Statistics>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Statistics s = response.body().getData();
                    ((TextView) homeView.findViewById(R.id.tv_total)).setText(String.valueOf(s.getTotal()));
                    ((TextView) homeView.findViewById(R.id.tv_plate_count)).setText(String.valueOf(s.getPlateCount()));
                    ((TextView) homeView.findViewById(R.id.tv_vehicle_count)).setText(String.valueOf(s.getVehicleCount()));
                    ((TextView) homeView.findViewById(R.id.tv_vin_count)).setText(String.valueOf(s.getVinCount()));
                    ((TextView) homeView.findViewById(R.id.tv_license_count)).setText(String.valueOf(s.getLicenseCount()));

                    // 更新饼图
                    com.vehicle.recognition.utils.PieChartView pieChart = homeView.findViewById(R.id.pie_chart);
                    if (pieChart != null) {
                        pieChart.setData(
                            new String[]{"车牌", "品牌", "VIN", "行驶证"},
                            new int[]{s.getPlateCount(), s.getVehicleCount(), s.getVinCount(), s.getLicenseCount()}
                        );
                    }
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<Statistics>> call, Throwable t) {}
        });

        // 加载最近记录
        RecyclerView rvRecent = homeView.findViewById(R.id.rv_recent);
        rvRecent.setLayoutManager(new LinearLayoutManager(this));
        RecordAdapter adapter = new RecordAdapter();
        adapter.setOnItemClickListener(item -> {
            Intent intent = new Intent(this, RecordDetailActivity.class);
            intent.putExtra("record_id", item.getId());
            startActivity(intent);
        });
        rvRecent.setAdapter(adapter);

        RetrofitClient.getApiService().getRecords(userId, "", "", 1, 5).enqueue(new Callback<ApiResponse<RecordListData>>() {
            @Override
            public void onResponse(Call<ApiResponse<RecordListData>> call, Response<ApiResponse<RecordListData>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    RecordListData data = response.body().getData();
                    if (data.getRecords() != null && !data.getRecords().isEmpty()) {
                        adapter.setData(data.getRecords());
                        homeView.findViewById(R.id.tv_empty).setVisibility(View.GONE);
                    } else {
                        homeView.findViewById(R.id.tv_empty).setVisibility(View.VISIBLE);
                    }
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<RecordListData>> call, Throwable t) {}
        });
    }

    // ==================== 识别页 ====================
    private void showRecognize() {
        recognizeView = LayoutInflater.from(this).inflate(R.layout.fragment_recognize, fragmentContainer, false);
        fragmentContainer.addView(recognizeView);

        recognizeView.findViewById(R.id.card_plate).setOnClickListener(v -> {
            Intent intent = new Intent(this, ImportActivity.class);
            intent.putExtra("type", "plate");
            startActivity(intent);
        });
        recognizeView.findViewById(R.id.card_vehicle).setOnClickListener(v -> {
            Intent intent = new Intent(this, ImportActivity.class);
            intent.putExtra("type", "vehicle");
            startActivity(intent);
        });
        recognizeView.findViewById(R.id.card_vin).setOnClickListener(v -> {
            Intent intent = new Intent(this, ImportActivity.class);
            intent.putExtra("type", "vin");
            startActivity(intent);
        });
        recognizeView.findViewById(R.id.card_license).setOnClickListener(v -> {
            Intent intent = new Intent(this, ImportActivity.class);
            intent.putExtra("type", "license");
            startActivity(intent);
        });
    }

    // ==================== 记录页 ====================
    private RecordAdapter recordsAdapter;
    private String currentFilter = "";
    private int currentPage = 1;
    private int totalRecords = 0;
    private boolean isLoadingMore = false;
    private static final int PAGE_SIZE = 15;

    private void showRecords() {
        recordsView = LayoutInflater.from(this).inflate(R.layout.fragment_records, fragmentContainer, false);
        fragmentContainer.addView(recordsView);

        RecyclerView rv = recordsView.findViewById(R.id.rv_records);
        rv.setLayoutManager(new LinearLayoutManager(this));
        recordsAdapter = new RecordAdapter();
        recordsAdapter.setOnItemClickListener(item -> {
            Intent intent = new Intent(this, RecordDetailActivity.class);
            intent.putExtra("record_id", item.getId());
            startActivity(intent);
        });
        recordsAdapter.setOnItemLongClickListener((item, pos) -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("删除记录")
                    .setMessage("确定要删除这条识别记录吗？")
                    .setPositiveButton("删除", (d, w) -> deleteRecord(item.getId(), pos))
                    .setNegativeButton("取消", null)
                    .show();
        });
        rv.setAdapter(recordsAdapter);

        // 分页：滚动到底部加载更多
        rv.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                LinearLayoutManager lm = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (lm != null && !isLoadingMore) {
                    int lastVisible = lm.findLastVisibleItemPosition();
                    int total = lm.getItemCount();
                    if (lastVisible >= total - 2 && recordsAdapter.getItemCount() < totalRecords) {
                        loadMoreRecords();
                    }
                }
            }
        });

        // 搜索
        recordsView.findViewById(R.id.btn_search).setOnClickListener(v -> {
            currentPage = 1;
            refreshRecords();
        });

        // 筛选标签
        setupFilterTabs();

        currentFilter = "";
        currentPage = 1;
        refreshRecords();
    }

    private void setupFilterTabs() {
        TextView tabAll = recordsView.findViewById(R.id.tab_all);
        TextView tabPlate = recordsView.findViewById(R.id.tab_plate);
        TextView tabVehicle = recordsView.findViewById(R.id.tab_vehicle);
        TextView tabVin = recordsView.findViewById(R.id.tab_vin);
        TextView tabLicense = recordsView.findViewById(R.id.tab_license);

        View.OnClickListener tabClick = v -> {
            // 重置所有标签样式
            tabAll.setBackgroundResource(R.drawable.bg_button_outline);
            tabAll.setTextColor(getResources().getColor(R.color.primary));
            tabPlate.setBackgroundResource(R.drawable.bg_button_outline);
            tabPlate.setTextColor(getResources().getColor(R.color.primary));
            tabVehicle.setBackgroundResource(R.drawable.bg_button_outline);
            tabVehicle.setTextColor(getResources().getColor(R.color.primary));
            tabVin.setBackgroundResource(R.drawable.bg_button_outline);
            tabVin.setTextColor(getResources().getColor(R.color.primary));
            tabLicense.setBackgroundResource(R.drawable.bg_button_outline);
            tabLicense.setTextColor(getResources().getColor(R.color.primary));

            // 选中当前标签
            TextView selected = (TextView) v;
            selected.setBackgroundResource(R.drawable.bg_button_green);
            selected.setTextColor(getResources().getColor(R.color.white));

            // 设置筛选类型
            if (v.getId() == R.id.tab_all) currentFilter = "";
            else if (v.getId() == R.id.tab_plate) currentFilter = "plate";
            else if (v.getId() == R.id.tab_vehicle) currentFilter = "vehicle";
            else if (v.getId() == R.id.tab_vin) currentFilter = "vin";
            else if (v.getId() == R.id.tab_license) currentFilter = "license";

            currentPage = 1;
            refreshRecords();
        };

        tabAll.setOnClickListener(tabClick);
        tabPlate.setOnClickListener(tabClick);
        tabVehicle.setOnClickListener(tabClick);
        tabVin.setOnClickListener(tabClick);
        tabLicense.setOnClickListener(tabClick);
    }

    private void refreshRecords() {
        if (recordsView == null) return;
        int userId = SpUtils.getUserId(this);
        android.widget.EditText etSearch = recordsView.findViewById(R.id.et_search);
        String keyword = etSearch != null ? etSearch.getText().toString().trim() : "";

        RetrofitClient.getApiService().getRecords(userId, keyword, currentFilter, 1, PAGE_SIZE).enqueue(new Callback<ApiResponse<RecordListData>>() {
            @Override
            public void onResponse(Call<ApiResponse<RecordListData>> call, Response<ApiResponse<RecordListData>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    RecordListData data = response.body().getData();
                    totalRecords = data.getTotal();
                    currentPage = 1;
                    if (data.getRecords() != null && !data.getRecords().isEmpty()) {
                        recordsAdapter.setData(data.getRecords());
                        recordsView.findViewById(R.id.tv_empty_records).setVisibility(View.GONE);
                    } else {
                        recordsAdapter.setData(null);
                        recordsView.findViewById(R.id.tv_empty_records).setVisibility(View.VISIBLE);
                    }
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<RecordListData>> call, Throwable t) {
                ToastUtils.show(MainActivity.this, "加载失败: " + t.getMessage());
            }
        });
    }

    private void loadMoreRecords() {
        if (isLoadingMore || recordsView == null) return;
        isLoadingMore = true;
        int userId = SpUtils.getUserId(this);
        android.widget.EditText etSearch = recordsView.findViewById(R.id.et_search);
        String keyword = etSearch != null ? etSearch.getText().toString().trim() : "";
        int nextPage = currentPage + 1;

        RetrofitClient.getApiService().getRecords(userId, keyword, currentFilter, nextPage, PAGE_SIZE).enqueue(new Callback<ApiResponse<RecordListData>>() {
            @Override
            public void onResponse(Call<ApiResponse<RecordListData>> call, Response<ApiResponse<RecordListData>> response) {
                isLoadingMore = false;
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    RecordListData data = response.body().getData();
                    if (data.getRecords() != null && !data.getRecords().isEmpty()) {
                        currentPage = nextPage;
                        recordsAdapter.addData(data.getRecords());
                    }
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<RecordListData>> call, Throwable t) {
                isLoadingMore = false;
            }
        });
    }

    private void deleteRecord(int recordId, int position) {
        RetrofitClient.getApiService().deleteRecord(recordId).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    ToastUtils.show(MainActivity.this, "删除成功");
                    recordsAdapter.removeItem(position);
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                ToastUtils.show(MainActivity.this, "删除失败");
            }
        });
    }

    // ==================== 个人中心 ====================
    private void showProfile() {
        profileView = LayoutInflater.from(this).inflate(R.layout.fragment_profile, fragmentContainer, false);
        fragmentContainer.addView(profileView);

        profileView.findViewById(R.id.btn_edit_profile).setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });

        profileView.findViewById(R.id.btn_logout).setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("退出登录")
                    .setMessage("确定要退出登录吗？")
                    .setPositiveButton("确定", (d, w) -> {
                        SpUtils.logout(this);
                        startActivity(new Intent(this, LoginActivity.class));
                        finish();
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });

        refreshProfile();
    }

    private void refreshProfile() {
        if (profileView == null) return;
        int userId = SpUtils.getUserId(this);

        RetrofitClient.getApiService().getUser(userId).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    User user = response.body().getData();
                    SpUtils.saveUser(MainActivity.this, user);

                    ((TextView) profileView.findViewById(R.id.tv_nickname)).setText(
                            user.getNickname() != null && !user.getNickname().isEmpty() ? user.getNickname() : user.getUsername());
                    ((TextView) profileView.findViewById(R.id.tv_username)).setText("@" + user.getUsername());

                    CircleImageView ivAvatar = profileView.findViewById(R.id.iv_profile_avatar);
                    if (user.getAvatarUrl() != null && !user.getAvatarUrl().isEmpty()) {
                        Glide.with(MainActivity.this).load(user.getAvatarUrl()).into(ivAvatar);
                    }
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {}
        });

        // 加载统计
        RetrofitClient.getApiService().getStatistics(userId).enqueue(new Callback<ApiResponse<Statistics>>() {
            @Override
            public void onResponse(Call<ApiResponse<Statistics>> call, Response<ApiResponse<Statistics>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Statistics s = response.body().getData();
                    ((TextView) profileView.findViewById(R.id.tv_stat_total)).setText(String.valueOf(s.getTotal()));
                    ((TextView) profileView.findViewById(R.id.tv_stat_plate)).setText(String.valueOf(s.getPlateCount()));
                    ((TextView) profileView.findViewById(R.id.tv_stat_vehicle)).setText(String.valueOf(s.getVehicleCount()));
                    ((TextView) profileView.findViewById(R.id.tv_stat_vin)).setText(String.valueOf(s.getVinCount()));
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<Statistics>> call, Throwable t) {}
        });
    }
}
