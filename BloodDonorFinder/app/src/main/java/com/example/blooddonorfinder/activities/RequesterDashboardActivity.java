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
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.blooddonorfinder.MainActivity;
import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.api.RetrofitClient;
import com.example.blooddonorfinder.models.LoginResponse;
import com.example.blooddonorfinder.models.NotificationItem;
import com.example.blooddonorfinder.models.User;
import com.example.blooddonorfinder.utils.ProfileImageHelper;
import com.google.android.material.navigation.NavigationView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RequesterDashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageButton btnMenu, btnNotifications;
    private TextView txtNotifBadge, txtViewAllRequests;

    private Button btnAPlus, btnAMinus, btnBPlus, btnBMinus, btnABPlus, btnABMinus, btnOPlus, btnOMinus;
    private Button btnCreateRequest;

    private int currentUserId = -1;
    private String currentUserName = "User";
    private String currentUserRole = "Requester";

    private final Handler refreshHandler = new Handler(Looper.getMainLooper());
    private final Runnable refreshRunnable = new Runnable() {
        @Override
        public void run() {
            loadNotificationCount();
            refreshUserProfileLive();
            refreshHandler.postDelayed(this, 5000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_requester_dashboard);

        initViews();
        loadSessionData();
        setupDrawerMenu();
        setupTopButtons();
        setupBloodTypeButtons();
        setupDrawerHeader();
        loadNotificationCount();
        refreshUserProfileLive();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSessionData();
        setupDrawerHeader();
        loadNotificationCount();
        refreshUserProfileLive();
        setupDrawerMenu();
        refreshHandler.post(refreshRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        refreshHandler.removeCallbacks(refreshRunnable);
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        btnMenu = findViewById(R.id.btnMenu);
        btnNotifications = findViewById(R.id.btnNotifications);
        txtNotifBadge = findViewById(R.id.txtNotifBadge);
        txtViewAllRequests = findViewById(R.id.txtViewAllRequests);

        btnAPlus = findViewById(R.id.btnAPlus);
        btnAMinus = findViewById(R.id.btnAMinus);
        btnBPlus = findViewById(R.id.btnBPlus);
        btnBMinus = findViewById(R.id.btnBMinus);
        btnABPlus = findViewById(R.id.btnABPlus);
        btnABMinus = findViewById(R.id.btnABMinus);
        btnOPlus = findViewById(R.id.btnOPlus);
        btnOMinus = findViewById(R.id.btnOMinus);

        btnCreateRequest = findViewById(R.id.btnCreateRequest);
    }

    private void loadSessionData() {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        currentUserId = prefs.getInt("user_id", -1);
        currentUserName = prefs.getString("user_name", "User");
        currentUserRole = prefs.getString("user_role", "Requester");
    }

    private void refreshUserProfileLive() {
        if (currentUserId == -1) return;

        RetrofitClient.getApiService().getUserProfile(currentUserId)
                .enqueue(new Callback<LoginResponse>() {
                    @Override
                    public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().getUser() != null) {
                            User user = response.body().getUser();

                            SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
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

                            loadSessionData();
                            setupDrawerHeader();
                            setupDrawerMenu();
                        }
                    }

                    @Override
                    public void onFailure(Call<LoginResponse> call, Throwable t) {
                    }
                });
    }

    private void setupDrawerHeader() {
        View headerView = navigationView.getHeaderView(0);
        if (headerView == null) return;

        TextView txtDrawerName = headerView.findViewById(R.id.txtDrawerName);
        TextView txtDrawerRole = headerView.findViewById(R.id.txtDrawerRole);
        ImageView imgDrawerProfile = headerView.findViewById(R.id.imgDrawerProfile);

        txtDrawerName.setText(currentUserName);
        txtDrawerRole.setText(capitalizeFirst(currentUserRole));
        ProfileImageHelper.loadProfilePicture(this, imgDrawerProfile);
    }

    private void setupTopButtons() {
        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(navigationView));
        btnNotifications.setOnClickListener(v ->
                startActivity(new Intent(RequesterDashboardActivity.this, NotificationActivity.class)));
        btnCreateRequest.setOnClickListener(v ->
                startActivity(new Intent(RequesterDashboardActivity.this, BloodRequestActivity.class)));
        txtViewAllRequests.setOnClickListener(v ->
                startActivity(new Intent(RequesterDashboardActivity.this, MyRequestsActivity.class)));
    }

    private void setupBloodTypeButtons() {
        View.OnClickListener bloodTypeClickListener = v -> {
            String bloodType = ((Button) v).getText().toString();

            Intent intent = new Intent(RequesterDashboardActivity.this, SearchDonorsActivity.class);
            intent.putExtra("blood_type", bloodType);
            startActivity(intent);
        };

        btnAPlus.setOnClickListener(bloodTypeClickListener);
        btnAMinus.setOnClickListener(bloodTypeClickListener);
        btnBPlus.setOnClickListener(bloodTypeClickListener);
        btnBMinus.setOnClickListener(bloodTypeClickListener);
        btnABPlus.setOnClickListener(bloodTypeClickListener);
        btnABMinus.setOnClickListener(bloodTypeClickListener);
        btnOPlus.setOnClickListener(bloodTypeClickListener);
        btnOMinus.setOnClickListener(bloodTypeClickListener);
    }

    private void setupDrawerMenu() {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        String status = prefs.getString("account_status", "Pending");
        boolean isApproved = "Approved".equalsIgnoreCase(status);

        if (navigationView.getMenu().findItem(R.id.nav_points) != null) {
            navigationView.getMenu().findItem(R.id.nav_points).setVisible(false);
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
            } else if (id == R.id.nav_my_requests) {
                startActivity(new Intent(this, MyRequestsActivity.class));
            } else if (id == R.id.nav_notifications) {
                startActivity(new Intent(this, NotificationActivity.class));
            } else if (id == R.id.nav_status) {
                startActivity(new Intent(this, StatusActivity.class));
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
            } else if (id == R.id.nav_about) {
                startActivity(new Intent(this, AboutUsActivity.class));
            } else if (id == R.id.nav_logout) {
                prefs.edit().clear().apply();

                Intent intent = new Intent(RequesterDashboardActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            drawerLayout.closeDrawer(navigationView);
            return true;
        });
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

    private String capitalizeFirst(String text) {
        if (text == null || text.trim().isEmpty()) return "User";
        text = text.trim();
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }
}