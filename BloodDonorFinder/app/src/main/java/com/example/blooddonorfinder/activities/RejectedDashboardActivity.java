package com.example.blooddonorfinder.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.blooddonorfinder.MainActivity;
import com.example.blooddonorfinder.R;
import com.google.android.material.navigation.NavigationView;

public class RejectedDashboardActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ImageButton btnMenu, btnNotifications;
    Button btnGoProfile, btnGoNotifications, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rejected_dashboard);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        btnMenu = findViewById(R.id.btnMenu);
        btnNotifications = findViewById(R.id.btnNotifications);
        btnGoProfile = findViewById(R.id.btnGoProfile);
        btnGoNotifications = findViewById(R.id.btnGoNotifications);
        btnLogout = findViewById(R.id.btnLogout);

        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(navigationView));

        btnNotifications.setOnClickListener(v ->
                startActivity(new Intent(RejectedDashboardActivity.this, NotificationActivity.class)));

        btnGoProfile.setOnClickListener(v ->
                startActivity(new Intent(RejectedDashboardActivity.this, ProfileActivity.class)));

        btnGoNotifications.setOnClickListener(v ->
                startActivity(new Intent(RejectedDashboardActivity.this, NotificationActivity.class)));

        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(RejectedDashboardActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                drawerLayout.closeDrawer(navigationView);
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
            } else if (id == R.id.nav_status) {
                startActivity(new Intent(this, StatusActivity.class));
            } else if (id == R.id.nav_about) {
                startActivity(new Intent(this, AboutUsActivity.class));
            } else if (id == R.id.nav_logout) {
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            drawerLayout.closeDrawer(navigationView);
            return true;
        });
    }
}