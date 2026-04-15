package com.example.blooddonorfinder.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.api.RetrofitClient;
import com.example.blooddonorfinder.models.BloodRequestItem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DonorRequestListActivity extends AppCompatActivity {

    ListView listViewRequests;
    int currentDonorId = -1;
    String currentDonorBloodType = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_request_list);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        listViewRequests = findViewById(R.id.listViewRequests);

        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        currentDonorId = prefs.getInt("user_id", -1);
        currentDonorBloodType = prefs.getString("blood_type", "");

        loadRequests();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRequests();
    }

    private void loadRequests() {
        RetrofitClient.getApiService().getBloodRequests()
                .enqueue(new Callback<List<BloodRequestItem>>() {
                    @Override
                    public void onResponse(Call<List<BloodRequestItem>> call, Response<List<BloodRequestItem>> response) {
                        if (response.isSuccessful() && response.body() != null) {

                            List<BloodRequestItem> allRequests = response.body();
                            List<BloodRequestItem> filteredRequests = new ArrayList<>();

                            // For donor-side display:
                            // get request blood types this donor can donate to
                            List<String> visibleRequestTypes = getRequestTypesThisDonorCanDonateTo(currentDonorBloodType);

                            for (BloodRequestItem item : allRequests) {
                                String status = item.getStatus() == null ? "" : item.getStatus().trim().toLowerCase();
                                String requestBloodType = item.getBlood_type() == null ? "" : item.getBlood_type().trim().toUpperCase();

                                boolean bloodTypeCompatible = visibleRequestTypes.contains(requestBloodType);
                                boolean showPending = status.contains("pending");
                                boolean acceptedByMe = item.getDonor_id() != null && item.getDonor_id() == currentDonorId;

                                if (bloodTypeCompatible && (showPending || acceptedByMe)) {
                                    filteredRequests.add(item);
                                }
                            }

                            BloodRequestAdapter adapter =
                                    new BloodRequestAdapter(DonorRequestListActivity.this, filteredRequests);
                            listViewRequests.setAdapter(adapter);

                            listViewRequests.setOnItemClickListener((parent, view, position, id) -> {
                                BloodRequestItem selected = filteredRequests.get(position);

                                Intent intent = new Intent(DonorRequestListActivity.this, DonorRequestDetailsActivity.class);
                                intent.putExtra("request_id", selected.getId());
                                startActivity(intent);
                            });

                            if (filteredRequests.isEmpty()) {
                                Toast.makeText(DonorRequestListActivity.this,
                                        "No compatible blood requests found.",
                                        Toast.LENGTH_SHORT).show();
                            }

                        } else {
                            Toast.makeText(DonorRequestListActivity.this,
                                    "Failed to load requests",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<BloodRequestItem>> call, Throwable t) {
                        Toast.makeText(DonorRequestListActivity.this,
                                "Error: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private List<String> getRequestTypesThisDonorCanDonateTo(String donorType) {
        if (donorType == null) return new ArrayList<>();

        donorType = donorType.trim().toUpperCase();

        switch (donorType) {
            case "O-":
                return Arrays.asList("O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+");
            case "O+":
                return Arrays.asList("O+", "A+", "B+", "AB+");
            case "A-":
                return Arrays.asList("A-", "A+", "AB-", "AB+");
            case "A+":
                return Arrays.asList("A+", "AB+");
            case "B-":
                return Arrays.asList("B-", "B+", "AB-", "AB+");
            case "B+":
                return Arrays.asList("B+", "AB+");
            case "AB-":
                return Arrays.asList("AB-", "AB+");
            case "AB+":
                return Arrays.asList("AB+");
            default:
                return new ArrayList<>();
        }
    }
}