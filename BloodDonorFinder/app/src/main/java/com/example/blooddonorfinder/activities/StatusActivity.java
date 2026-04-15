package com.example.blooddonorfinder.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.R;

public class StatusActivity extends AppCompatActivity {

    TextView txtStatusValue, txtRoleValue, txtAvailabilityValue, txtStatusDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_status);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        txtStatusValue = findViewById(R.id.txtStatusValue);
        txtRoleValue = findViewById(R.id.txtRoleValue);
        txtAvailabilityValue = findViewById(R.id.txtAvailabilityValue);
        txtStatusDescription = findViewById(R.id.txtStatusDescription);

        loadStatusData();
    }

    private void loadStatusData() {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);

        String status = prefs.getString("account_status", "N/A");
        String role = prefs.getString("user_role", "N/A");
        boolean availability = prefs.getBoolean("availability", false);

        txtStatusValue.setText("Status: " + status);
        txtRoleValue.setText("Role: " + role);
        txtAvailabilityValue.setText("Availability: " + (availability ? "Available" : "Not Available"));

        String description;

        if ("Approved".equalsIgnoreCase(status)) {
            description = "Your account is approved and you can access the features available for your role.";
        } else if ("Pending".equalsIgnoreCase(status)) {
            description = "Your account is still under admin review. Some features are temporarily unavailable.";
        } else if ("Rejected".equalsIgnoreCase(status)) {
            description = "Your account was rejected. Please contact the admin or register again with valid information.";
        } else {
            description = "Account status information is currently unavailable.";
        }

        txtStatusDescription.setText(description);
    }
}