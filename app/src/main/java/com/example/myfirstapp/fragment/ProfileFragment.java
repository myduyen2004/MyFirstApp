package com.example.myfirstapp.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myfirstapp.R;

public class ProfileFragment extends Fragment {

    private TextView tvProfileInfo;
    private String username;

    public ProfileFragment() {
    }

    public static ProfileFragment newInstance(String username) {
        ProfileFragment fragment = new ProfileFragment();
        Bundle args = new Bundle();
        args.putString("USERNAME", username);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            username = getArguments().getString("USERNAME");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        tvProfileInfo = view.findViewById(R.id.tvProfileInfo);

        String info = "👤 THÔNG TIN CÁ NHÂN\n\n" +
                "Tên đăng nhập: " + username + "\n" +
                "Vai trò: Quản trị viên\n" +
                "Email: " + username + "@example.com\n" +
                "Ngày tham gia: 01/01/2024";

        tvProfileInfo.setText(info);

        return view;
    }
}