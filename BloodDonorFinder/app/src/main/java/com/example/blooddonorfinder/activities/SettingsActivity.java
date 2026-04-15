package com.example.blooddonorfinder.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.MainActivity;
import com.example.blooddonorfinder.R;

public class SettingsActivity extends AppCompatActivity {

    Button btnTerms, btnPrivacy, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        btnTerms = findViewById(R.id.btnTerms);
        btnPrivacy = findViewById(R.id.btnPrivacy);
        btnLogout = findViewById(R.id.btnLogout);

        btnTerms.setOnClickListener(v -> showTermsDialog());
        btnPrivacy.setOnClickListener(v -> showPrivacyDialog());

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        btnLogout.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
            prefs.edit().clear().apply();

            Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void showTermsDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Terms & Conditions")
                .setMessage(
                        "1. Users must provide accurate information during registration.\n\n" +
                                "2. Uploaded ID and selfie are required for verification.\n\n" +
                                "3. The system is only for blood donation matching and communication.\n\n" +
                                "4. Admin has the right to approve or reject accounts.\n\n" +
                                "5. Misuse of the system may result in account rejection or restriction."
                )
                .setPositiveButton("Close", null)
                .show();
    }

    private void showPrivacyDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Privacy Policy")
                .setMessage(
                        "1. Personal data such as name, email, phone number, role, blood type, ID image, and selfie are collected for verification and matching purposes.\n\n" +
                                "2. Uploaded information is only used within the Blood Donor Finder system.\n\n" +
                                "3. The admin reviews user documents manually for approval.\n\n" +
                                "4. User data will not be shared outside the system without authorization.\n\n" +
                                "5. By using the app, you consent to the storage and processing of your data for system functionality."
                )
                .setPositiveButton("Close", null)
                .show();
    }
}