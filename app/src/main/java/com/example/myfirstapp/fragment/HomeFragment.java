package com.example.myfirstapp.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myfirstapp.R;
import com.example.myfirstapp.StudentListActivity;

public class HomeFragment extends Fragment {
    private TextView tvWelcome;
    private Button btnStudentList;
    private String username;

    public HomeFragment() {
        // Required empty public constructor
    }
    // Method để truyền username vào Fragment
    public static HomeFragment newInstance(String username) {
        HomeFragment fragment = new HomeFragment();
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
        // Inflate layout cho fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Ánh xạ views
        tvWelcome = view.findViewById(R.id.tvWelcome);
        btnStudentList = view.findViewById(R.id.btnStudentList);

        // Hiển thị tên user
        tvWelcome.setText("Xin chào, " + username + "! 👋");

        // Xử lý click
        btnStudentList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), StudentListActivity.class);
                intent.putExtra("USERNAME", username);
                startActivity(intent);
            }
        });

        return view;
    }
}
