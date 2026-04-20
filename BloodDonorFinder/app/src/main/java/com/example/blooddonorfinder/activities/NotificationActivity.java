package com.example.blooddonorfinder.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.api.RetrofitClient;
import com.example.blooddonorfinder.models.GenericResponse;
import com.example.blooddonorfinder.models.NotificationItem;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotificationActivity extends AppCompatActivity {

    private ListView listViewNotifications;
    private TextView txtNotifCount, txtUnreadAlerts, txtTotalAlerts, txtEmptyState;
    private ImageButton btnBack;
    private Button btnMarkAllAsRead;

    private int userId = -1;
    private List<NotificationItem> currentNotifications;

    private final Handler refreshHandler = new Handler(Looper.getMainLooper());
    private final Runnable refreshRunnable = new Runnable() {
        @Override
        public void run() {
            loadNotifications();
            refreshHandler.postDelayed(this, 5000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        initViews();
        setupListeners();

        SharedPreferences sessionPrefs = getSharedPreferences("user_session", MODE_PRIVATE);
        userId = sessionPrefs.getInt("user_id", -1);

        if (userId == -1) {
            Toast.makeText(this, "User session not found. Please login again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        loadNotifications();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotifications();
        refreshHandler.post(refreshRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        refreshHandler.removeCallbacks(refreshRunnable);
    }

    private void initViews() {
        listViewNotifications = findViewById(R.id.listViewNotifications);
        txtNotifCount = findViewById(R.id.txtNotifCount);
        txtUnreadAlerts = findViewById(R.id.txtUnreadAlerts);
        txtTotalAlerts = findViewById(R.id.txtTotalAlerts);
        txtEmptyState = findViewById(R.id.txtEmptyState);
        btnBack = findViewById(R.id.btnBack);
        btnMarkAllAsRead = findViewById(R.id.btnMarkAllAsRead);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnMarkAllAsRead.setOnClickListener(v -> markAllNotificationsAsRead());

        listViewNotifications.setOnItemClickListener((parent, view, position, id) -> {
            if (currentNotifications == null || position < 0 || position >= currentNotifications.size()) {
                return;
            }

            NotificationItem notif = currentNotifications.get(position);
            markNotificationAsReadAndOpen(notif);
        });
    }

    private void markNotificationAsReadAndOpen(NotificationItem notif) {
        if (notif == null) return;

        if (notif.getIs_read() == 0) {
            notif.setIs_read(1);

            NotificationAdapter adapter = (NotificationAdapter) listViewNotifications.getAdapter();
            if (adapter != null) {
                adapter.notifyDataSetChanged();
            }

            updateNotificationCounters();
        }

        openNotificationTarget(notif);

        RetrofitClient.getApiService().markNotificationAsRead(notif.getId())
                .enqueue(new Callback<GenericResponse>() {
                    @Override
                    public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                        loadNotifications();
                    }

                    @Override
                    public void onFailure(Call<GenericResponse> call, Throwable t) {
                    }
                });
    }

    private void markAllNotificationsAsRead() {
        if (currentNotifications == null || currentNotifications.isEmpty()) {
            Toast.makeText(this, "No notifications found.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean hasUnread = false;
        for (NotificationItem item : currentNotifications) {
            if (item.getIs_read() == 0) {
                hasUnread = true;
                break;
            }
        }

        if (!hasUnread) {
            Toast.makeText(this, "All notifications are already read.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnMarkAllAsRead.setEnabled(false);

        RetrofitClient.getApiService().markAllNotificationsAsRead(userId)
                .enqueue(new Callback<GenericResponse>() {
                    @Override
                    public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                        btnMarkAllAsRead.setEnabled(true);

                        if (response.isSuccessful() && response.body() != null) {
                            for (NotificationItem item : currentNotifications) {
                                item.setIs_read(1);
                            }

                            NotificationAdapter adapter = (NotificationAdapter) listViewNotifications.getAdapter();
                            if (adapter != null) {
                                adapter.notifyDataSetChanged();
                            }

                            updateNotificationCounters();
                            Toast.makeText(NotificationActivity.this, "All notifications marked as read.", Toast.LENGTH_SHORT).show();
                            loadNotifications();
                        } else {
                            Toast.makeText(NotificationActivity.this, "Failed to mark all as read.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<GenericResponse> call, Throwable t) {
                        btnMarkAllAsRead.setEnabled(true);
                        Toast.makeText(NotificationActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void openNotificationTarget(NotificationItem notif) {
        String type = notif.getType();
        int referenceId = notif.getReferenceId();

        if (type == null || type.trim().isEmpty()) {
            Toast.makeText(NotificationActivity.this, "This notification has no action.", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (type) {
            case "blood_request":
            case "request_accepted":
            case "donation_completed":
                openRequestDetailsByRole(referenceId);
                break;

            case "chat":
                openChat(notif);
                break;

            default:
                Toast.makeText(NotificationActivity.this, "This notification is not clickable yet.", Toast.LENGTH_SHORT).show();
                break;
        }
    }

    private void openRequestDetailsByRole(int requestId) {
        if (requestId <= 0) {
            Toast.makeText(this, "Invalid request reference.", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        String role = prefs.getString("user_role", "");

        Intent intent;

        if ("donor".equalsIgnoreCase(role)) {
            intent = new Intent(this, DonorRequestDetailsActivity.class);
        } else {
            intent = new Intent(this, RequesterRequestDetailsActivity.class);
        }

        intent.putExtra("request_id", requestId);
        startActivity(intent);
    }

    private void openChat(NotificationItem notif) {
        int conversationId = notif.getReferenceId();

        if (conversationId <= 0) {
            Toast.makeText(this, "Invalid chat reference.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("conversation_id", conversationId);
        intent.putExtra("current_user_id", userId);
        intent.putExtra("other_user_name", notif.getOtherUserName().isEmpty() ? "Chat" : notif.getOtherUserName());
        intent.putExtra("other_user_role", notif.getOtherUserRole().isEmpty() ? "User" : notif.getOtherUserRole());
        intent.putExtra("other_user_blood_type", notif.getOtherUserBloodType());
        startActivity(intent);
    }

    private void loadNotifications() {
        RetrofitClient.getApiService().getNotifications(userId)
                .enqueue(new Callback<List<NotificationItem>>() {
                    @Override
                    public void onResponse(Call<List<NotificationItem>> call, Response<List<NotificationItem>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<NotificationItem> notifications = response.body();
                            currentNotifications = notifications;

                            int totalCount = notifications.size();
                            int unreadCount = 0;

                            for (NotificationItem item : notifications) {
                                if (item.getIs_read() == 0) {
                                    unreadCount++;
                                }
                            }

                            txtNotifCount.setText(String.valueOf(totalCount));
                            txtUnreadAlerts.setText(String.valueOf(unreadCount));
                            txtTotalAlerts.setText(String.valueOf(totalCount));

                            btnMarkAllAsRead.setVisibility(notifications.isEmpty() ? View.GONE : View.VISIBLE);

                            if (notifications.isEmpty()) {
                                txtEmptyState.setVisibility(View.VISIBLE);
                                listViewNotifications.setVisibility(View.GONE);
                            } else {
                                txtEmptyState.setVisibility(View.GONE);
                                listViewNotifications.setVisibility(View.VISIBLE);

                                NotificationAdapter adapter =
                                        new NotificationAdapter(NotificationActivity.this, notifications);
                                listViewNotifications.setAdapter(adapter);
                                setListViewHeightBasedOnChildren(listViewNotifications);
                            }

                        } else {
                            Toast.makeText(NotificationActivity.this,
                                    "Failed to load notifications",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<NotificationItem>> call, Throwable t) {
                        Toast.makeText(NotificationActivity.this,
                                "Error: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void updateNotificationCounters() {
        if (currentNotifications == null) return;

        int totalCount = currentNotifications.size();
        int unreadCount = 0;

        for (NotificationItem item : currentNotifications) {
            if (item.getIs_read() == 0) {
                unreadCount++;
            }
        }

        txtNotifCount.setText(String.valueOf(totalCount));
        txtUnreadAlerts.setText(String.valueOf(unreadCount));
        txtTotalAlerts.setText(String.valueOf(totalCount));
    }

    private void setListViewHeightBasedOnChildren(ListView listView) {
        if (listView.getAdapter() == null) return;

        int totalHeight = 0;
        for (int i = 0; i < listView.getAdapter().getCount(); i++) {
            View listItem = listView.getAdapter().getView(i, null, listView);
            listItem.measure(
                    View.MeasureSpec.makeMeasureSpec(listView.getWidth(), View.MeasureSpec.AT_MOST),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            );
            totalHeight += listItem.getMeasuredHeight();
        }

        int dividerHeight = listView.getDividerHeight() * (listView.getAdapter().getCount() - 1);
        int extraSpacing = 24 * listView.getAdapter().getCount();

        android.view.ViewGroup.LayoutParams params = listView.getLayoutParams();
        params.height = totalHeight + dividerHeight + extraSpacing;
        listView.setLayoutParams(params);
        listView.requestLayout();
    }
}