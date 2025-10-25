package com.example.myfirstapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import com.example.myfirstapp.fragment.HomeFragment;
import com.example.myfirstapp.fragment.ProfileFragment;
import com.example.myfirstapp.fragment.SettingsFragment;
import com.example.myfirstapp.utils.SharedPreferencesHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class MainContainerActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private String username;
    private SharedPreferencesHelper prefsHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_container);

        prefsHelper = new SharedPreferencesHelper(this);

        // Nhận username
        Intent intent = getIntent();
        username = intent.getStringExtra("USERNAME");

        // Ánh xạ BottomNavigationView
        bottomNav = findViewById(R.id.bottom_navigation);

        // Load HomeFragment đầu tiên
        loadFragment(HomeFragment.newInstance(username));

        // Xử lý click Bottom Navigation
        bottomNav.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment selectedFragment = null;
                int itemId = item.getItemId();

                if (itemId == R.id.nav_home) {
                    selectedFragment = HomeFragment.newInstance(username);
                } else if (itemId == R.id.nav_profile) {
                    selectedFragment = ProfileFragment.newInstance(username);
                } else if (itemId == R.id.nav_settings) {
                    selectedFragment = SettingsFragment.newInstance();
                } else if (itemId == R.id.nav_logout) {
                    showLogoutDialog();
                    return false;
                }

                if (selectedFragment != null) {
                    loadFragment(selectedFragment);
                }

                return true;
            }
        });
    }

    // Load Fragment
    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }

    // Dialog đăng xuất
    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("🚪 Xác nhận đăng xuất")
                .setMessage("Bạn có chắc muốn đăng xuất không?")
                .setPositiveButton("Đăng xuất", (dialog, which) -> {
                    prefsHelper.clearAll();
                    Intent intent = new Intent(MainContainerActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    public void onBackPressed() {
        // Hiện dialog xác nhận thoát
        new AlertDialog.Builder(this)
                .setTitle("Thoát ứng dụng")
                .setMessage("Bạn có muốn thoát ứng dụng?")
                .setPositiveButton("Thoát", (dialog, which) -> {
                    super.onBackPressed();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}