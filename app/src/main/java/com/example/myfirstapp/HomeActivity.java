package com.example.myfirstapp;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myfirstapp.utils.SharedPreferencesHelper;

public class HomeActivity extends AppCompatActivity {
    private TextView tvWelcome, tvUsername;
    private Button btnStudentList, btnProfile, btnSettings, btnLogout;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvUsername = findViewById(R.id.tvUsername);
        btnStudentList = findViewById(R.id.btnStudentList);
        btnProfile = findViewById(R.id.btnProfile);
        btnSettings = findViewById(R.id.btnSettings);
        btnLogout = findViewById(R.id.btnLogout);

        //Nhận dữ liệu từ MainActivity
        Intent intent = getIntent();
        String username = intent.getStringExtra("USERNAME");

        //Hiển thị username
        tvUsername.setText("Xin chào: " + username);
        // Xử lý nút Quản lý sinh viên
        btnStudentList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, StudentListActivity.class);
                intent.putExtra("USERNAME", username);
                startActivity(intent);
            }
        });
        // Xử lý nút Profile
        btnProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(HomeActivity.this,
                        "Chức năng Profile đang phát triển",
                        Toast.LENGTH_SHORT).show();
            }
        });
        // Xử lý nút Settings
        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(HomeActivity.this,
                        "Chức năng Settings đang phát triển",
                        Toast.LENGTH_SHORT).show();
            }
        });
        //Xử lí đăng xuất
        //Có Dialog xác nhận
        btnLogout.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                showLogoutDialog();
            }
        });
    }
    //Hiển thị dialog xác nhận đăng xuất
    private void showLogoutDialog(){
        new AlertDialog.Builder(this)
                .setTitle("🚪 Xác nhận đăng xuất")
                .setMessage("Bạn có chắc muốn đăng xuất không?")
                .setPositiveButton("Đăng xuất", new DialogInterface.OnClickListener(){
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // Xóa thông tin đăng nhập
                SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(HomeActivity.this);
                prefsHelper.clearAll();

                Toast.makeText(HomeActivity.this,
                        "✅ Đã đăng xuất!",
                        Toast.LENGTH_SHORT).show();

                // Quay về MainActivity
                Intent intent = new Intent(HomeActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish(); //Đóng Activity
            }
        })
        .setNegativeButton("Hủy", null)
                .show();
    }
}