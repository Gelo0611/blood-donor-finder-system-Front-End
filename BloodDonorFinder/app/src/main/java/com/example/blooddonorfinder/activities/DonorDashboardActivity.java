package com.example.blooddonorfinder.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.blooddonorfinder.MainActivity;
import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.api.RetrofitClient;
import com.example.blooddonorfinder.models.GenericResponse;
import com.example.blooddonorfinder.models.LoginResponse;
import com.example.blooddonorfinder.models.NotificationItem;
import com.example.blooddonorfinder.models.User;
import com.example.blooddonorfinder.utils.ProfileImageHelper;
import com.google.android.material.navigation.NavigationView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DonorDashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageButton btnMenu, btnNotifications;
    private Button btnProfile, btnLogout, btnViewRequests, btnDonationHistory;
    private Switch switchAvailability;
    private TextView txtAvailabilityStatus, txtNotifBadge;

    private TextView txtWelcomeDonor, txtDonorName, txtDonorBloodType, txtDonorRole;
    private TextView txtDonorPoints, txtDonorRank, txtDonorBadgeIcon;
    private ImageView imgDonorProfile;

    private boolean isInitializing = true;
    private int currentUserId = -1;

    private final Handler notifHandler = new Handler(Looper.getMainLooper());
    private final Runnable notifRunnable = new Runnable() {
        @Override
        public void run() {
            loadNotificationCount();
            notifHandler.postDelayed(this, 5000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_dashboard);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        btnMenu = findViewById(R.id.btnMenu);
        btnNotifications = findViewById(R.id.btnNotifications);
        btnProfile = findViewById(R.id.btnProfile);
        btnLogout = findViewById(R.id.btnLogout);
        btnViewRequests = findViewById(R.id.btnViewRequests);
        btnDonationHistory = findViewById(R.id.btnDonationHistory);
        switchAvailability = findViewById(R.id.switchAvailability);
        txtAvailabilityStatus = findViewById(R.id.txtAvailabilityStatus);
        txtNotifBadge = findViewById(R.id.txtNotifBadge);

        txtWelcomeDonor = findViewById(R.id.txtWelcomeDonor);
        txtDonorName = findViewById(R.id.txtDonorName);
        txtDonorBloodType = findViewById(R.id.txtDonorBloodType);
        txtDonorRole = findViewById(R.id.txtDonorRole);
        txtDonorPoints = findViewById(R.id.txtDonorPoints);
        txtDonorRank = findViewById(R.id.txtDonorRank);
        txtDonorBadgeIcon = findViewById(R.id.txtDonorBadgeIcon);
        imgDonorProfile = findViewById(R.id.imgDonorProfile);

        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        currentUserId = prefs.getInt("user_id", -1);

        setupDrawerMenu();
        loadDashboardUserDataFromPrefs();
        setupDrawerHeader();
        refreshUserProfileLive();
        loadSavedAvailability();
        loadNotificationCount();

        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(navigationView));
        btnNotifications.setOnClickListener(v -> startActivity(new Intent(this, NotificationActivity.class)));
        btnProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
        btnViewRequests.setOnClickListener(v -> startActivity(new Intent(this, DonorRequestListActivity.class)));
        btnDonationHistory.setOnClickListener(v -> startActivity(new Intent(this, DonationHistoryActivity.class)));
        btnLogout.setOnClickListener(v -> logoutUser());

        switchAvailability.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isInitializing) return;
            updateAvailability(isChecked);
        });

        isInitializing = false;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardUserDataFromPrefs();
        setupDrawerHeader();
        refreshUserProfileLive();
        loadNotificationCount();
        setupDrawerMenu();
        notifHandler.post(notifRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        notifHandler.removeCallbacks(notifRunnable);
    }

    private void refreshUserProfileLive() {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        if (userId == -1) {
            loadDashboardUserDataFromPrefs();
            setupDrawerHeader();
            setupDrawerMenu();
            return;
        }

        RetrofitClient.getApiService().getUserProfile(userId)
                .enqueue(new Callback<LoginResponse>() {
                    @Override
                    public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().getUser() != null) {
                            User user = response.body().getUser();

                            SharedPreferences.Editor editor = prefs.edit();
                            editor.putString("user_name", user.getName());
                            editor.putString("user_email", user.getEmail());
                            editor.putString("user_role", user.getRole());
                            editor.putString("blood_type", user.getBlood_type());
                            editor.putString("phone", user.getPhone());
                            editor.putString("location", user.getLocation());
                            editor.putString("account_status", user.getAccount_status());
                            editor.putBoolean("availability", user.isAvailability());
                            editor.putInt("donor_points", user.getDonor_points());

                            if (user.getProfile_picture() != null && !user.getProfile_picture().trim().isEmpty()) {
                                editor.putString("profile_picture", user.getProfile_picture());
                            }

                            editor.apply();
                        }

                        setupDrawerHeader();
                        loadDashboardUserDataFromPrefs();
                        loadSavedAvailability();
                        setupDrawerMenu();
                    }

                    @Override
                    public void onFailure(Call<LoginResponse> call, Throwable t) {
                        setupDrawerHeader();
                        loadDashboardUserDataFromPrefs();
                        setupDrawerMenu();
                    }
                });
    }

    private void setupDrawerHeader() {
        View headerView = navigationView.getHeaderView(0);
        if (headerView == null) return;

        TextView txtDrawerName = headerView.findViewById(R.id.txtDrawerName);
        TextView txtDrawerRole = headerView.findViewById(R.id.txtDrawerRole);
        ImageView imgDrawerProfile = headerView.findViewById(R.id.imgDrawerProfile);

        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        String name = prefs.getString("user_name", "User Name");
        String role = prefs.getString("user_role", "Donor");

        txtDrawerName.setText(name);
        txtDrawerRole.setText(capitalizeFirst(role));

        ProfileImageHelper.loadProfilePicture(this, imgDrawerProfile);
    }

    private void setupDrawerMenu() {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        String status = prefs.getString("account_status", "Pending");
        boolean isApproved = "Approved".equalsIgnoreCase(status);

        if (navigationView.getMenu().findItem(R.id.nav_my_requests) != null) {
            navigationView.getMenu().findItem(R.id.nav_my_requests).setVisible(false);
        }

        if (navigationView.getMenu().findItem(R.id.nav_points) != null) {
            navigationView.getMenu().findItem(R.id.nav_points).setVisible(true);
        }

        if (navigationView.getMenu().findItem(R.id.nav_messages) != null) {
            navigationView.getMenu().findItem(R.id.nav_messages).setVisible(isApproved);
        }

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                drawerLayout.closeDrawer(navigationView);
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
            } else if (id == R.id.nav_messages) {
                if (isApproved) {
                    startActivity(new Intent(this, ChatListActivity.class));
                } else {
                    Toast.makeText(this, "Messages are only available for approved accounts.", Toast.LENGTH_SHORT).show();
                }
            } else if (id == R.id.nav_notifications) {
                startActivity(new Intent(this, NotificationActivity.class));
            } else if (id == R.id.nav_points) {
                startActivity(new Intent(this, DonorPointsActivity.class));
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
            } else if (id == R.id.nav_status) {
                startActivity(new Intent(this, StatusActivity.class));
            } else if (id == R.id.nav_about) {
                startActivity(new Intent(this, AboutUsActivity.class));
            } else if (id == R.id.nav_logout) {
                logoutUser();
            }

            drawerLayout.closeDrawer(navigationView);
            return true;
        });
    }

    private void loadDashboardUserDataFromPrefs() {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);

        String name = prefs.getString("user_name", "Donor");
        String bloodType = prefs.getString("blood_type", "N/A");
        String status = prefs.getString("account_status", "Approved");
        int donorPoints = prefs.getInt("donor_points", 0);

        String rank = getDonorRank(donorPoints);

        txtWelcomeDonor.setText(name);
        txtDonorName.setText(name);
        txtDonorBloodType.setText("Blood Type: " + bloodType);
        txtDonorRole.setText(status + " Donor");
        txtDonorPoints.setText(String.valueOf(donorPoints));
        txtDonorRank.setText(rank);
        txtDonorBadgeIcon.setText(getBadgeIcon(rank));

        ProfileImageHelper.loadProfilePicture(this, imgDonorProfile);
    }

    private void loadSavedAvailability() {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        boolean availability = prefs.getBoolean("availability", false);

        switchAvailability.setChecked(availability);
        txtAvailabilityStatus.setText("Current Status: " + (availability ? "Available" : "Not Available"));
    }

    private void loadNotificationCount() {
        if (currentUserId == -1 || txtNotifBadge == null) {
            if (txtNotifBadge != null) txtNotifBadge.setVisibility(View.GONE);
            return;
        }

        RetrofitClient.getApiService().getNotifications(currentUserId)
                .enqueue(new Callback<List<NotificationItem>>() {
                    @Override
                    public void onResponse(Call<List<NotificationItem>> call, Response<List<NotificationItem>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            int unreadCount = 0;

                            for (NotificationItem item : response.body()) {
                                if (item.getIs_read() == 0) {
                                    unreadCount++;
                                }
                            }

                            if (unreadCount > 0) {
                                txtNotifBadge.setText(String.valueOf(unreadCount));
                                txtNotifBadge.setVisibility(View.VISIBLE);
                            } else {
                                txtNotifBadge.setVisibility(View.GONE);
                            }
                        } else {
                            txtNotifBadge.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<NotificationItem>> call, Throwable t) {
                        txtNotifBadge.setVisibility(View.GONE);
                    }
                });
    }

    private void updateAvailability(boolean isAvailable) {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        if (userId == -1) {
            Toast.makeText(this, "User session not found. Please login again.", Toast.LENGTH_LONG).show();
            return;
        }

        int availabilityValue = isAvailable ? 1 : 0;

        RetrofitClient.getApiService().updateAvailability(userId, availabilityValue)
                .enqueue(new Callback<GenericResponse>() {
                    @Override
                    public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            prefs.edit().putBoolean("availability", isAvailable).apply();
                            txtAvailabilityStatus.setText("Current Status: " + (isAvailable ? "Available" : "Not Available"));
                            Toast.makeText(DonorDashboardActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                        } else {
                            switchAvailability.setChecked(!isAvailable);
                            Toast.makeText(DonorDashboardActivity.this, "Failed to update availability", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<GenericResponse> call, Throwable t) {
                        switchAvailability.setChecked(!isAvailable);
                        Toast.makeText(DonorDashboardActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void logoutUser() {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        prefs.edit().clear().apply();

        Intent intent = new Intent(DonorDashboardActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private String getDonorRank(int points) {
        if (points >= 150) return "Hero Donor";
        if (points >= 100) return "Elite Donor";
        if (points >= 60) return "Blood Champion";
        if (points >= 30) return "Lifesaver";
        if (points >= 10) return "Active Donor";
        return "New Donor";
    }

    private String getBadgeIcon(String rank) {
        switch (rank) {
            case "New Donor":
                return "★";
            case "Active Donor":
                return "✦";
            case "Lifesaver":
                return "❤";
            case "Blood Champion":
                return "⚔";
            case "Elite Donor":
                return "◆";
            case "Hero Donor":
                return "👑";
            default:
                return "★";
        }
    }

    private String capitalizeFirst(String text) {
        if (text == null || text.trim().isEmpty()) return "User";
        text = text.trim();
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }
}