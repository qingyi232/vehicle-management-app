package com.vehicle.recognition.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.vehicle.recognition.R;
import com.vehicle.recognition.api.RetrofitClient;
import com.vehicle.recognition.model.ApiResponse;
import com.vehicle.recognition.model.User;
import com.vehicle.recognition.utils.ToastUtils;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private EditText etUsername, etNickname, etPassword, etPasswordConfirm;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etUsername = findViewById(R.id.et_username);
        etNickname = findViewById(R.id.et_nickname);
        etPassword = findViewById(R.id.et_password);
        etPasswordConfirm = findViewById(R.id.et_password_confirm);
        btnRegister = findViewById(R.id.btn_register);
        TextView tvToLogin = findViewById(R.id.tv_to_login);

        btnRegister.setOnClickListener(v -> doRegister());
        tvToLogin.setOnClickListener(v -> finish());
    }

    private void doRegister() {
        String username = etUsername.getText().toString().trim();
        String nickname = etNickname.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String passwordConfirm = etPasswordConfirm.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            ToastUtils.show(this, "请输入用户名和密码");
            return;
        }
        if (password.length() < 6) {
            ToastUtils.show(this, "密码长度不能少于6位");
            return;
        }
        if (!password.equals(passwordConfirm)) {
            ToastUtils.show(this, "两次密码输入不一致");
            return;
        }

        btnRegister.setEnabled(false);
        btnRegister.setText("注册中...");

        Map<String, String> body = new HashMap<>();
        body.put("username", username);
        body.put("password", password);
        body.put("nickname", nickname.isEmpty() ? username : nickname);

        RetrofitClient.getApiService().register(body).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                btnRegister.setEnabled(true);
                btnRegister.setText(R.string.register);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<User> apiResp = response.body();
                    if (apiResp.isSuccess()) {
                        ToastUtils.show(RegisterActivity.this, "注册成功，请登录");
                        finish();
                    } else {
                        ToastUtils.show(RegisterActivity.this, apiResp.getMsg());
                    }
                } else {
                    ToastUtils.show(RegisterActivity.this, "注册失败，请检查网络");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                btnRegister.setEnabled(true);
                btnRegister.setText(R.string.register);
                ToastUtils.show(RegisterActivity.this, "网络连接失败: " + t.getMessage());
            }
        });
    }
}
