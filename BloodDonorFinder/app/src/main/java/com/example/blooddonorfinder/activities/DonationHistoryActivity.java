package com.example.blooddonorfinder.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.api.RetrofitClient;
import com.example.blooddonorfinder.models.BloodRequestItem;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DonationHistoryActivity extends AppCompatActivity {

    private ListView listViewHistory;
    private TextView txtEmptyHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donation_history);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        listViewHistory = findViewById(R.id.listViewHistory);
        txtEmptyHistory = findViewById(R.id.txtEmptyHistory);

        loadDonationHistory();
    }

    private void loadDonationHistory() {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        int currentDonorId = prefs.getInt("user_id", -1);

        RetrofitClient.getApiService().getBloodRequests()
                .enqueue(new Callback<List<BloodRequestItem>>() {
                    @Override
                    public void onResponse(Call<List<BloodRequestItem>> call, Response<List<BloodRequestItem>> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            List<BloodRequestItem> completed = new ArrayList<>();

                            for (BloodRequestItem item : response.body()) {

                                boolean isMine = item.getDonor_id() != null &&
                                        item.getDonor_id() == currentDonorId;

                                boolean isCompleted = item.getStatus() != null &&
                                        item.getStatus().equalsIgnoreCase("Completed");

                                if (isMine && isCompleted) {
                                    completed.add(item);
                                }
                            }

                            if (completed.isEmpty()) {
                                txtEmptyHistory.setText("No completed donations yet.");
                                txtEmptyHistory.setVisibility(View.VISIBLE);
                                listViewHistory.setVisibility(View.GONE);
                            } else {
                                txtEmptyHistory.setVisibility(View.GONE);
                                listViewHistory.setVisibility(View.VISIBLE);

                                BloodRequestAdapter adapter =
                                        new BloodRequestAdapter(DonationHistoryActivity.this, completed);

                                listViewHistory.setAdapter(adapter);
                            }

                        } else {
                            Toast.makeText(DonationHistoryActivity.this,
                                    "Failed to load history", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<BloodRequestItem>> call, Throwable t) {
                        Toast.makeText(DonationHistoryActivity.this,
                                "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}