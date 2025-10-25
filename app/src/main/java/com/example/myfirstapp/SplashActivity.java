package com.example.myfirstapp;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.myfirstapp.utils.SharedPreferencesHelper;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 2000; // 2 giây

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.ivLogo);
        TextView appName = findViewById(R.id.tvAppName);

        // Load animation
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        logo.startAnimation(fadeIn);
        appName.startAnimation(fadeIn);

        // Chuyển màn hình sau 2 giây
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(SplashActivity.this);

                Intent intent;
                if (prefsHelper.isLoggedIn() && prefsHelper.isRememberMe()) {
                    // Auto login
                    intent = new Intent(SplashActivity.this, MainContainerActivity.class);
                    intent.putExtra("USERNAME", prefsHelper.getUsername());
                } else {
                    // Vào màn hình login
                    intent = new Intent(SplashActivity.this, MainActivity.class);
                }

                startActivity(intent);
                finish();
            }
        }, SPLASH_DURATION);
    }
}