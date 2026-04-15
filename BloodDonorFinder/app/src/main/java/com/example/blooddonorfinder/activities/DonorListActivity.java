package com.example.blooddonorfinder.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.api.RetrofitClient;
import com.example.blooddonorfinder.models.User;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DonorListActivity extends AppCompatActivity {

    private TextView txtBloodType;
    private ListView listViewDonors;
    private TextView txtEmptyMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_list);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        txtBloodType = findViewById(R.id.txtBloodType);
        listViewDonors = findViewById(R.id.listViewDonors);
        txtEmptyMessage = findViewById(R.id.txtEmptyMessage);

        String bloodType = getIntent().getStringExtra("blood_type");

        if (bloodType == null || bloodType.trim().isEmpty()) {
            txtBloodType.setText("Selected Blood Type: None");
            showEmptyMessage("No blood type selected.");
            Toast.makeText(this, "No blood type received.", Toast.LENGTH_SHORT).show();
            return;
        }

        txtBloodType.setText("Selected Blood Type: " + bloodType);
        loadDonors(bloodType);
    }

    private void loadDonors(String bloodType) {
        showLoadingState();

        RetrofitClient.getApiService().searchDonors(bloodType, "")
                .enqueue(new Callback<List<User>>() {
                    @Override
                    public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<User> donors = response.body();

                            if (donors.isEmpty()) {
                                showEmptyMessage("No available donors found for blood type " + bloodType + ".");
                                listViewDonors.setAdapter(null);
                                return;
                            }

                            try {
                                DonorAdapter adapter = new DonorAdapter(DonorListActivity.this, donors);
                                listViewDonors.setAdapter(adapter);
                                listViewDonors.setVisibility(View.VISIBLE);
                                txtEmptyMessage.setVisibility(View.GONE);
                            } catch (Exception e) {
                                showEmptyMessage("Failed to display donors.");
                                Toast.makeText(DonorListActivity.this, "Adapter error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            }

                        } else {
                            showEmptyMessage("Failed to load donors.");
                            Toast.makeText(DonorListActivity.this, "Failed to load donors", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<User>> call, Throwable t) {
                        showEmptyMessage("Unable to connect to server.");
                        Toast.makeText(DonorListActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void showLoadingState() {
        txtEmptyMessage.setText("Loading donors...");
        txtEmptyMessage.setVisibility(View.VISIBLE);
        listViewDonors.setVisibility(View.GONE);
    }

    private void showEmptyMessage(String message) {
        txtEmptyMessage.setText(message);
        txtEmptyMessage.setVisibility(View.VISIBLE);
        listViewDonors.setVisibility(View.GONE);
    }
}