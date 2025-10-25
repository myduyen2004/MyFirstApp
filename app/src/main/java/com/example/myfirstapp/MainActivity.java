package com.example.myfirstapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myfirstapp.utils.SharedPreferencesHelper;

public class MainActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private CheckBox cbRememberMe;
    private SharedPreferencesHelper prefsHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        prefsHelper = new SharedPreferencesHelper(this);

        // Kiểm tra đã đăng nhập chưa
        if (prefsHelper.isLoggedIn() && prefsHelper.isRememberMe()) {
            // Tự động chuyển sang HomeActivity
            goToHome(prefsHelper.getUsername());
            return;
        }

        // Ánh xạ view
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        cbRememberMe = findViewById(R.id.cbRememberMe);

        // Load username nếu đã lưu
        if (prefsHelper.isRememberMe()) {
            etUsername.setText(prefsHelper.getUsername());
            cbRememberMe.setChecked(true);
        }
        // Xử lý sự kiện đăng nhập
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = etUsername.getText().toString().trim();
                String password = etPassword.getText().toString().trim();
                // Kiểm tra rỗng
                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Vui lòng điền đủ thông tin", Toast.LENGTH_SHORT).show();
                    return;
                }
                // Kiểm tra đăng nhập
                if (username.equals("admin") && password.equals("123456")) {
                    // Lưu thông tin đăng nhập
                    prefsHelper.setLoggedIn(true);
                    prefsHelper.setUsername(username);
                    prefsHelper.setRememberMe(cbRememberMe.isChecked());

                    Toast.makeText(MainActivity.this,
                            "Đăng nhập thành công!",
                            Toast.LENGTH_SHORT).show();
                    // Chuyển sang HomeActivity và truyền username
                    goToHome(username);
                } else {
                    Toast.makeText(MainActivity.this, "Sai tên hoặc mật khẩu!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
    private void goToHome(String username) {
        Intent intent = new Intent(MainActivity.this, MainContainerActivity.class);
        intent.putExtra("USERNAME", username);
        startActivity(intent);
        finish();
    }
}
