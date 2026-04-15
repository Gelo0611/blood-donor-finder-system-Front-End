package com.example.blooddonorfinder.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.api.RetrofitClient;
import com.example.blooddonorfinder.models.BloodRequestItem;
import com.example.blooddonorfinder.models.ConversationResponse;
import com.example.blooddonorfinder.models.GenericResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RequesterRequestDetailsActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView txtBloodType, txtHospital, txtLocation, txtContactNumber, txtUrgency, txtNotes, txtStatus;
    private Button btnEditRequest, btnDeleteRequest, btnMarkCompleted, btnChatDonor;

    private int requestId = -1;
    private int currentUserId = -1;
    private BloodRequestItem currentRequest;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_requester_request_details);

        btnBack = findViewById(R.id.btnBack);
        txtBloodType = findViewById(R.id.txtBloodType);
        txtHospital = findViewById(R.id.txtHospital);
        txtLocation = findViewById(R.id.txtLocation);
        txtContactNumber = findViewById(R.id.txtContactNumber);
        txtUrgency = findViewById(R.id.txtUrgency);
        txtNotes = findViewById(R.id.txtNotes);
        txtStatus = findViewById(R.id.txtStatus);

        btnEditRequest = findViewById(R.id.btnEditRequest);
        btnDeleteRequest = findViewById(R.id.btnDeleteRequest);
        btnMarkCompleted = findViewById(R.id.btnMarkCompleted);
        btnChatDonor = findViewById(R.id.btnChatDonor);

        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        currentUserId = prefs.getInt("user_id", -1);

        requestId = getIntent().getIntExtra("request_id", -1);

        btnBack.setOnClickListener(v -> finish());

        btnEditRequest.setOnClickListener(v -> {
            if (currentRequest == null) return;

            Intent intent = new Intent(RequesterRequestDetailsActivity.this, BloodRequestActivity.class);
            intent.putExtra("request_id", currentRequest.getId());
            intent.putExtra("blood_type", currentRequest.getBlood_type());
            intent.putExtra("hospital_name", currentRequest.getHospital_name());
            intent.putExtra("location", currentRequest.getLocation());
            intent.putExtra("contact_number", currentRequest.getContact_number());
            intent.putExtra("urgency_level", currentRequest.getUrgency_level());
            intent.putExtra("notes", currentRequest.getNotes());
            startActivity(intent);
        });

        btnDeleteRequest.setOnClickListener(v -> deleteRequest());
        btnMarkCompleted.setOnClickListener(v -> markCompleted());
        btnChatDonor.setOnClickListener(v -> openChat());

        if (requestId == -1) {
            Toast.makeText(this, "Invalid request id.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadRequestDetails();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (requestId != -1) {
            loadRequestDetails();
        }
    }

    private void loadRequestDetails() {
        RetrofitClient.getApiService().getBloodRequestDetails(requestId)
                .enqueue(new Callback<BloodRequestItem>() {
                    @Override
                    public void onResponse(Call<BloodRequestItem> call, Response<BloodRequestItem> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            currentRequest = response.body();
                            bindRequest(currentRequest);
                        } else {
                            Toast.makeText(RequesterRequestDetailsActivity.this, "Failed to load request details.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<BloodRequestItem> call, Throwable t) {
                        Toast.makeText(RequesterRequestDetailsActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void bindRequest(BloodRequestItem item) {
        String status = safe(item.getStatus());

        txtBloodType.setText(safe(item.getBlood_type()));
        txtHospital.setText("Hospital: " + safe(item.getHospital_name()));
        txtLocation.setText("Location: " + safe(item.getLocation()));
        txtContactNumber.setText("Contact Number: " + safe(item.getContact_number()));
        txtUrgency.setText("Urgency: " + safe(item.getUrgency_level()));
        txtNotes.setText("Notes: " + safe(item.getNotes()));
        txtStatus.setText("Status: " + status);

        boolean isPending = status.equalsIgnoreCase("Pending");
        boolean isAccepted = status.equalsIgnoreCase("Accepted");
        boolean isCompleted = status.equalsIgnoreCase("Completed");
        boolean hasDonor = item.getDonor_id() != null && item.getDonor_id() > 0;

        btnEditRequest.setEnabled(isPending);
        btnDeleteRequest.setEnabled(!isCompleted);
        btnMarkCompleted.setEnabled(isAccepted);

        btnEditRequest.setAlpha(isPending ? 1f : 0.5f);
        btnDeleteRequest.setAlpha(isCompleted ? 0.5f : 1f);
        btnMarkCompleted.setAlpha(isAccepted ? 1f : 0.5f);

        if (hasDonor && isAccepted) {
            btnChatDonor.setVisibility(View.VISIBLE);
        } else {
            btnChatDonor.setVisibility(View.GONE);
        }
    }

    private void openChat() {
        if (requestId <= 0 || currentUserId <= 0) {
            Toast.makeText(this, "Unable to open chat.", Toast.LENGTH_SHORT).show();
            return;
        }

        RetrofitClient.getApiService().getOrCreateConversation(requestId, currentUserId)
                .enqueue(new Callback<ConversationResponse>() {
                    @Override
                    public void onResponse(Call<ConversationResponse> call, Response<ConversationResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()
                                && response.body().getConversation() != null) {

                            Intent intent = new Intent(RequesterRequestDetailsActivity.this, ChatActivity.class);
                            intent.putExtra("conversation_id", response.body().getConversation().getId());
                            intent.putExtra("current_user_id", currentUserId);
                            intent.putExtra("other_user_name", response.body().getConversation().getOther_user_name());
                            intent.putExtra("other_user_role", response.body().getConversation().getOther_user_role());
                            intent.putExtra("other_user_blood_type", response.body().getConversation().getOther_user_blood_type());
                            startActivity(intent);

                        } else {
                            Toast.makeText(RequesterRequestDetailsActivity.this, "Failed to open chat.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ConversationResponse> call, Throwable t) {
                        Toast.makeText(RequesterRequestDetailsActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void deleteRequest() {
        if (requestId == -1) return;

        RetrofitClient.getApiService().deleteBloodRequest(requestId)
                .enqueue(new Callback<GenericResponse>() {
                    @Override
                    public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(RequesterRequestDetailsActivity.this,
                                    response.body().getMessage(),
                                    Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(RequesterRequestDetailsActivity.this,
                                    "Failed to delete request.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<GenericResponse> call, Throwable t) {
                        Toast.makeText(RequesterRequestDetailsActivity.this,
                                "Error: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void markCompleted() {
        if (requestId == -1) return;

        RetrofitClient.getApiService().markCompleted(requestId)
                .enqueue(new Callback<GenericResponse>() {
                    @Override
                    public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(RequesterRequestDetailsActivity.this,
                                    response.body().getMessage(),
                                    Toast.LENGTH_SHORT).show();
                            loadRequestDetails();
                        } else {
                            Toast.makeText(RequesterRequestDetailsActivity.this,
                                    "Failed to mark request as completed.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<GenericResponse> call, Throwable t) {
                        Toast.makeText(RequesterRequestDetailsActivity.this,
                                "Error: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}