package com.example.blooddonorfinder.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.R;
import android.widget.ImageButton;

public class AboutUsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about_us);
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }
}