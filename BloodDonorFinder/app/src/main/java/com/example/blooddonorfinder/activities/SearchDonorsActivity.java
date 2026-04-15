package com.example.blooddonorfinder.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.R;

public class SearchDonorsActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView txtSelectedBloodType;
    private Button btnViewMatchingDonors;

    private String selectedBloodType = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_donors);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> onBackPressed());

        btnBack = findViewById(R.id.btnBack);
        txtSelectedBloodType = findViewById(R.id.txtSelectedBloodType);
        btnViewMatchingDonors = findViewById(R.id.btnViewMatchingDonors);

        selectedBloodType = getIntent().getStringExtra("blood_type");

        if (selectedBloodType == null || selectedBloodType.trim().isEmpty()) {
            selectedBloodType = "";
            Toast.makeText(this, "No blood type selected", Toast.LENGTH_SHORT).show();
        }

        txtSelectedBloodType.setText(
                selectedBloodType.isEmpty() ? "No blood type selected" : selectedBloodType
        );

        btnBack.setOnClickListener(v -> finish());

        btnViewMatchingDonors.setOnClickListener(v -> {
            if (selectedBloodType.isEmpty()) {
                Toast.makeText(SearchDonorsActivity.this, "Please select a blood type first", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(SearchDonorsActivity.this, DonorListActivity.class);
            intent.putExtra("blood_type", selectedBloodType);
            startActivity(intent);
        });
    }
}