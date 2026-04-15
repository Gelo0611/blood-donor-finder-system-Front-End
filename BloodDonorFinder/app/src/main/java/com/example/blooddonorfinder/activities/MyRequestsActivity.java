package com.example.blooddonorfinder.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.adapters.MyRequestsAdapter;
import com.example.blooddonorfinder.api.RetrofitClient;
import com.example.blooddonorfinder.models.BloodRequestItem;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyRequestsActivity extends AppCompatActivity {

    private RecyclerView recyclerMyRequests;
    private TextView txtEmptyState;
    private MyRequestsAdapter adapter;
    private final List<BloodRequestItem> myRequestList = new ArrayList<>();
    private int currentUserId = -1;

    private final Handler refreshHandler = new Handler(Looper.getMainLooper());
    private final Runnable refreshRunnable = new Runnable() {
        @Override
        public void run() {
            loadMyRequests();
            refreshHandler.postDelayed(this, 5000); // every 5 seconds
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_requests);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        recyclerMyRequests = findViewById(R.id.recyclerMyRequests);
        txtEmptyState = findViewById(R.id.txtEmptyState);

        recyclerMyRequests.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MyRequestsAdapter(this, myRequestList);
        recyclerMyRequests.setAdapter(adapter);

        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        currentUserId = prefs.getInt("user_id", -1);

        if (currentUserId == -1) {
            Toast.makeText(this, "User session not found. Please login again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        loadMyRequests();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMyRequests();
        refreshHandler.post(refreshRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        refreshHandler.removeCallbacks(refreshRunnable);
    }

    private void loadMyRequests() {
        RetrofitClient.getApiService().getBloodRequests()
                .enqueue(new Callback<List<BloodRequestItem>>() {
                    @Override
                    public void onResponse(Call<List<BloodRequestItem>> call, Response<List<BloodRequestItem>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<BloodRequestItem> allRequests = response.body();
                            myRequestList.clear();

                            for (BloodRequestItem item : allRequests) {
                                if (item.getRequester_id() == currentUserId) {
                                    myRequestList.add(item);
                                }
                            }

                            adapter.notifyDataSetChanged();
                            updateEmptyState();
                        } else {
                            Toast.makeText(MyRequestsActivity.this, "Failed to load requests.", Toast.LENGTH_LONG).show();
                            updateEmptyState();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<BloodRequestItem>> call, Throwable t) {
                        Toast.makeText(MyRequestsActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        updateEmptyState();
                    }
                });
    }

    private void updateEmptyState() {
        if (myRequestList.isEmpty()) {
            txtEmptyState.setVisibility(View.VISIBLE);
            recyclerMyRequests.setVisibility(View.GONE);
        } else {
            txtEmptyState.setVisibility(View.GONE);
            recyclerMyRequests.setVisibility(View.VISIBLE);
        }
    }
}