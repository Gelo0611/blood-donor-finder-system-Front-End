package com.example.blooddonorfinder.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.MainActivity;
import com.example.blooddonorfinder.R;

public class ApprovedDashboardActivity extends AppCompatActivity {

    Button btnSearchDonors, btnBloodRequest, btnNotifications, btnProfile, btnAvailability, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_approved_dashboard);

        btnSearchDonors = findViewById(R.id.btnSearchDonors);
        btnBloodRequest = findViewById(R.id.btnBloodRequest);
        btnNotifications = findViewById(R.id.btnNotifications);
        btnProfile = findViewById(R.id.btnProfile);
        btnAvailability = findViewById(R.id.btnAvailability);
        btnLogout = findViewById(R.id.btnLogout);

        btnSearchDonors.setOnClickListener(v ->
                startActivity(new Intent(ApprovedDashboardActivity.this, SearchDonorsActivity.class)));

        btnBloodRequest.setOnClickListener(v ->
                startActivity(new Intent(ApprovedDashboardActivity.this, BloodRequestActivity.class)));

        btnNotifications.setOnClickListener(v ->
                startActivity(new Intent(ApprovedDashboardActivity.this, NotificationActivity.class)));

        btnProfile.setOnClickListener(v ->
                startActivity(new Intent(ApprovedDashboardActivity.this, ProfileActivity.class)));

        btnAvailability.setOnClickListener(v ->
                startActivity(new Intent(ApprovedDashboardActivity.this, AvailabilityActivity.class)));

        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(ApprovedDashboardActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}