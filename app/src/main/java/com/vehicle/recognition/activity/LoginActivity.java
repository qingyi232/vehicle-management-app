package com.vehicle.recognition.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.vehicle.recognition.R;
import com.vehicle.recognition.api.ApiService;
import com.vehicle.recognition.api.RetrofitClient;
import com.vehicle.recognition.model.ApiResponse;
import com.vehicle.recognition.model.User;
import com.vehicle.recognition.utils.SpUtils;
import com.vehicle.recognition.utils.ToastUtils;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        TextView tvToRegister = findViewById(R.id.tv_to_register);

        btnLogin.setOnClickListener(v -> doLogin());
        tvToRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void doLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            ToastUtils.show(this, "请输入用户名和密码");
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("登录中...");

        Map<String, String> body = new HashMap<>();
        body.put("username", username);
        body.put("password", password);

        RetrofitClient.getApiService().login(body).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                btnLogin.setEnabled(true);
                btnLogin.setText(R.string.login);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<User> apiResp = response.body();
                    if (apiResp.isSuccess()) {
                        SpUtils.saveUser(LoginActivity.this, apiResp.getData());
                        ToastUtils.show(LoginActivity.this, "登录成功");
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else {
                        ToastUtils.show(LoginActivity.this, apiResp.getMsg());
                    }
                } else {
                    ToastUtils.show(LoginActivity.this, "登录失败，请检查网络");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                btnLogin.setEnabled(true);
                btnLogin.setText(R.string.login);
                ToastUtils.show(LoginActivity.this, "网络连接失败: " + t.getMessage());
            }
        });
    }
}
