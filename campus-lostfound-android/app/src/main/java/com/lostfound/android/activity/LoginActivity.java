package com.lostfound.android.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.lostfound.android.R;
import com.lostfound.android.bean.UserBean;
import com.lostfound.android.network.ApiService;
import com.lostfound.android.network.HttpUtil;
import com.lostfound.android.network.Result;
import com.lostfound.android.util.SpUtil;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private Gson gson = new Gson();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SpUtil.init(this);

        // 如果已登录，直接跳转
        if (SpUtil.getLong("userId", 0) > 0) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);
        initViews();

        btnLogin.setOnClickListener(v -> doLogin());
        tvRegister.setOnClickListener(v -> showRegisterDialog());
    }

    private void initViews() {
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
    }

    private void doLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "请输入学号和密码", Toast.LENGTH_SHORT).show();
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("登录中...");

        Map<String, String> params = new HashMap<>();
        params.put("username", username);
        params.put("password", password);

        HttpUtil.post(ApiService.USER_LOGIN, params, new HttpUtil.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                btnLogin.setEnabled(true);
                btnLogin.setText("登录");
                try {
                    Result result = gson.fromJson(response, Result.class);
                    if (result != null && result.isSuccess()) {
                        UserBean user = gson.fromJson(gson.toJson(result.getData()), UserBean.class);
                        if (user != null) {
                            SpUtil.putLong("userId", user.getId());
                            SpUtil.putString("username", user.getUsername());
                            SpUtil.putString("realName", user.getRealName() != null ? user.getRealName() : "");
                            SpUtil.putString("phone", user.getPhone() != null ? user.getPhone() : "");

                            Toast.makeText(LoginActivity.this, "登录成功", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(LoginActivity.this, MainActivity.class));
                            finish();
                        }
                    } else {
                        Toast.makeText(LoginActivity.this,
                                result != null ? result.getMsg() : "登录失败", Toast.LENGTH_LONG).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(LoginActivity.this, "解析数据失败", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(String error) {
                btnLogin.setEnabled(true);
                btnLogin.setText("登录");
                Toast.makeText(LoginActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showRegisterDialog() {
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final EditText etUser = new EditText(this);
        etUser.setHint("学号");
        etUser.setTextSize(16);
        layout.addView(etUser);

        final EditText etPass = new EditText(this);
        etPass.setHint("密码");
        etPass.setInputType(android.text.InputType.TYPE_CLASS_TEXT |
                android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        etPass.setTextSize(16);
        android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = 16;
        layout.addView(etPass, lp);

        final EditText etPhone = new EditText(this);
        etPhone.setHint("手机号（选填）");
        etPhone.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        etPhone.setTextSize(16);
        lp = new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = 16;
        layout.addView(etPhone, lp);

        new AlertDialog.Builder(this)
                .setTitle("注册新账号")
                .setView(layout)
                .setPositiveButton("注册", (d, which) -> {
                    String username = etUser.getText().toString().trim();
                    String password = etPass.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();

                    if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
                        Toast.makeText(this, "学号和密码不能为空", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Map<String, String> params = new HashMap<>();
                    params.put("username", username);
                    params.put("password", password);
                    params.put("realName", username); // 默认真实姓名
                    if (!TextUtils.isEmpty(phone)) {
                        params.put("phone", phone);
                    }

                    HttpUtil.post(ApiService.USER_REGISTER, params, new HttpUtil.HttpCallback() {
                        @Override
                        public void onSuccess(String response) {
                            try {
                                Result result = gson.fromJson(response, Result.class);
                                if (result != null && result.isSuccess()) {
                                    Toast.makeText(LoginActivity.this, "注册成功，请登录", Toast.LENGTH_SHORT).show();
                                    etUsername.setText(username);
                                    etPassword.setText(password);
                                } else {
                                    Toast.makeText(LoginActivity.this,
                                            result != null ? result.getMsg() : "注册失败", Toast.LENGTH_LONG).show();
                                }
                            } catch (Exception e) {
                                Toast.makeText(LoginActivity.this, "注册失败", Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onFailure(String error) {
                            Toast.makeText(LoginActivity.this, error, Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton("取消", null)
                .show();
    }
}
