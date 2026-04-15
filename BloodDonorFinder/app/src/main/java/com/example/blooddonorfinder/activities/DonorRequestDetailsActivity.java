package com.example.blooddonorfinder.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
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

public class DonorRequestDetailsActivity extends AppCompatActivity {

    TextView txtBloodType, txtHospital, txtLocation, txtContact, txtUrgency, txtNotes, txtStatus;
    Button btnCallRequester, btnAcceptRequest, btnChatRequester;
    String contactNumber = "";
    int requestId = -1;
    int currentDonorId = -1;
    String currentStatus = "";
    Integer currentAssignedDonorId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_request_details);

        txtBloodType = findViewById(R.id.txtBloodType);
        txtHospital = findViewById(R.id.txtHospital);
        txtLocation = findViewById(R.id.txtLocation);
        txtContact = findViewById(R.id.txtContact);
        txtUrgency = findViewById(R.id.txtUrgency);
        txtNotes = findViewById(R.id.txtNotes);
        txtStatus = findViewById(R.id.txtStatus);
        btnCallRequester = findViewById(R.id.btnCallRequester);
        btnAcceptRequest = findViewById(R.id.btnAcceptRequest);
        btnChatRequester = findViewById(R.id.btnChatRequester);

        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        currentDonorId = prefs.getInt("user_id", -1);

        requestId = getIntent().getIntExtra("request_id", -1);

        if (requestId == -1) {
            Toast.makeText(this, "Invalid request", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadRequestDetails(requestId);

        btnCallRequester.setOnClickListener(v -> {
            if (!contactNumber.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + contactNumber));
                startActivity(intent);
            } else {
                Toast.makeText(this, "No contact number found", Toast.LENGTH_SHORT).show();
            }
        });

        btnAcceptRequest.setOnClickListener(v -> acceptRequest());
        btnChatRequester.setOnClickListener(v -> openChat());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (requestId != -1) {
            loadRequestDetails(requestId);
        }
    }

    private void loadRequestDetails(int requestId) {
        RetrofitClient.getApiService().getBloodRequestDetails(requestId)
                .enqueue(new Callback<BloodRequestItem>() {
                    @Override
                    public void onResponse(Call<BloodRequestItem> call, Response<BloodRequestItem> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            BloodRequestItem item = response.body();

                            contactNumber = item.getContact_number();
                            currentStatus = item.getStatus() == null ? "" : item.getStatus();
                            currentAssignedDonorId = item.getDonor_id();

                            txtBloodType.setText("Blood Type: " + safe(item.getBlood_type()));
                            txtHospital.setText("Hospital: " + safe(item.getHospital_name()));
                            txtLocation.setText("Location: " + safe(item.getLocation()));
                            txtContact.setText("Contact Number: " + safe(item.getContact_number()));
                            txtUrgency.setText("Urgency: " + safe(item.getUrgency_level()));
                            txtNotes.setText("Notes: " + safe(item.getNotes()));
                            txtStatus.setText("Status: " + safe(item.getStatus()));

                            updateAcceptButtonState();
                            updateChatButtonState();
                        } else {
                            Toast.makeText(DonorRequestDetailsActivity.this,
                                    "Failed to load request details",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<BloodRequestItem> call, Throwable t) {
                        Toast.makeText(DonorRequestDetailsActivity.this,
                                "Error: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void updateAcceptButtonState() {
        String statusLower = currentStatus == null ? "" : currentStatus.toLowerCase();

        if (statusLower.contains("completed")) {
            btnAcceptRequest.setText("Already Completed");
            btnAcceptRequest.setEnabled(false);
            btnAcceptRequest.setAlpha(0.5f);
            return;
        }

        if (currentAssignedDonorId != null) {
            if (currentAssignedDonorId == currentDonorId) {
                btnAcceptRequest.setText("Accepted by You");
                btnAcceptRequest.setEnabled(false);
                btnAcceptRequest.setAlpha(0.7f);
            } else {
                btnAcceptRequest.setText("Accepted by Another Donor");
                btnAcceptRequest.setEnabled(false);
                btnAcceptRequest.setAlpha(0.5f);
            }
            return;
        }

        btnAcceptRequest.setText("Accept Request");
        btnAcceptRequest.setEnabled(true);
        btnAcceptRequest.setAlpha(1f);
    }

    private void updateChatButtonState() {
        String statusLower = currentStatus == null ? "" : currentStatus.toLowerCase();

        boolean isAccepted = statusLower.contains("accepted");
        boolean isCompleted = statusLower.contains("completed");
        boolean assignedToMe = currentAssignedDonorId != null && currentAssignedDonorId == currentDonorId;

        boolean canChat = assignedToMe && isAccepted && !isCompleted;

        btnChatRequester.setVisibility(canChat ? android.view.View.VISIBLE : android.view.View.GONE);
    }

    private void acceptRequest() {
        if (currentDonorId == -1) {
            Toast.makeText(this, "Donor session not found.", Toast.LENGTH_LONG).show();
            return;
        }

        RetrofitClient.getApiService().acceptBloodRequest(requestId, currentDonorId)
                .enqueue(new Callback<GenericResponse>() {
                    @Override
                    public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(DonorRequestDetailsActivity.this,
                                    response.body().getMessage(),
                                    Toast.LENGTH_LONG).show();
                            loadRequestDetails(requestId);
                        } else {
                            String errorText = "Accept request failed";
                            try {
                                if (response.errorBody() != null) {
                                    errorText = response.errorBody().string();
                                }
                            } catch (Exception e) {
                                errorText = e.getMessage();
                            }

                            Toast.makeText(DonorRequestDetailsActivity.this,
                                    errorText,
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<GenericResponse> call, Throwable t) {
                        Toast.makeText(DonorRequestDetailsActivity.this,
                                "Error: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void openChat() {
        String statusLower = currentStatus == null ? "" : currentStatus.toLowerCase();

        if (statusLower.contains("completed")) {
            Toast.makeText(this,
                    "Chat is no longer available because this blood request is already completed.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        RetrofitClient.getApiService().getOrCreateConversation(requestId, currentDonorId)
                .enqueue(new Callback<ConversationResponse>() {
                    @Override
                    public void onResponse(Call<ConversationResponse> call, Response<ConversationResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            ConversationResponse.Conversation conv = response.body().getConversation();

                            Intent intent = new Intent(DonorRequestDetailsActivity.this, ChatActivity.class);
                            intent.putExtra("conversation_id", conv.getId());
                            intent.putExtra("current_user_id", currentDonorId);
                            intent.putExtra("other_user_name", conv.getOther_user_name());
                            intent.putExtra("other_user_role", conv.getOther_user_role());
                            intent.putExtra("other_user_blood_type", conv.getOther_user_blood_type());
                            startActivity(intent);
                        } else {
                            String msg = "Unable to open chat";
                            if (response.body() != null && response.body().getMessage() != null) {
                                msg = response.body().getMessage();
                            }
                            Toast.makeText(DonorRequestDetailsActivity.this, msg, Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ConversationResponse> call, Throwable t) {
                        Toast.makeText(DonorRequestDetailsActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}