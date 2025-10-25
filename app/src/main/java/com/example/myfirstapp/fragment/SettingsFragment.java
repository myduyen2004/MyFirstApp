package com.example.myfirstapp.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myfirstapp.R;

public class SettingsFragment extends Fragment {

    private Switch switchNotification, switchDarkMode;

    public SettingsFragment() {
    }

    public static SettingsFragment newInstance() {
        return new SettingsFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        switchNotification = view.findViewById(R.id.switchNotification);
        switchDarkMode = view.findViewById(R.id.switchDarkMode);

        switchNotification.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(getActivity(),
                    isChecked ? "Bật thông báo" : "Tắt thông báo",
                    Toast.LENGTH_SHORT).show();
        });

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(getActivity(),
                    "Chế độ tối đang phát triển",
                    Toast.LENGTH_SHORT).show();
        });

        return view;
    }
}