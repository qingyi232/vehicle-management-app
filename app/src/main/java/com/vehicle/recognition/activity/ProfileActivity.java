package com.vehicle.recognition.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.vehicle.recognition.R;
import com.vehicle.recognition.api.RetrofitClient;
import com.vehicle.recognition.model.ApiResponse;
import com.vehicle.recognition.model.User;
import com.vehicle.recognition.utils.SpUtils;
import com.vehicle.recognition.utils.ToastUtils;

import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private EditText etNickname, etPhone;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        etNickname = findViewById(R.id.et_nickname);
        etPhone = findViewById(R.id.et_phone);
        btnSave = findViewById(R.id.btn_save);

        loadUserInfo();

        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void loadUserInfo() {
        int userId = SpUtils.getUserId(this);
        RetrofitClient.getApiService().getUser(userId).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    User user = response.body().getData();
                    etNickname.setText(user.getNickname());
                    etPhone.setText(user.getPhone());
                    ((TextView) findViewById(R.id.tv_username)).setText("@" + user.getUsername());

                    CircleImageView ivAvatar = findViewById(R.id.iv_avatar);
                    if (user.getAvatarUrl() != null && !user.getAvatarUrl().isEmpty()) {
                        Glide.with(ProfileActivity.this).load(user.getAvatarUrl()).into(ivAvatar);
                    }
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                ToastUtils.show(ProfileActivity.this, "加载用户信息失败");
            }
        });
    }

    private void saveProfile() {
        String nickname = etNickname.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (nickname.isEmpty()) {
            ToastUtils.show(this, "昵称不能为空");
            return;
        }

        btnSave.setEnabled(false);
        btnSave.setText("保存中...");

        Map<String, String> body = new HashMap<>();
        body.put("nickname", nickname);
        body.put("phone", phone);

        int userId = SpUtils.getUserId(this);
        RetrofitClient.getApiService().updateUser(userId, body).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                btnSave.setEnabled(true);
                btnSave.setText("保存修改");

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    SpUtils.saveUser(ProfileActivity.this, response.body().getData());
                    ToastUtils.show(ProfileActivity.this, "保存成功");
                    finish();
                } else {
                    ToastUtils.show(ProfileActivity.this, "保存失败");
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                btnSave.setEnabled(true);
                btnSave.setText("保存修改");
                ToastUtils.show(ProfileActivity.this, "网络请求失败");
            }
        });
    }
}
