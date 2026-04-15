package com.example.blooddonorfinder.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.activities.BloodRequestActivity;
import com.example.blooddonorfinder.activities.ChatActivity;
import com.example.blooddonorfinder.api.RetrofitClient;
import com.example.blooddonorfinder.models.BloodRequestItem;
import com.example.blooddonorfinder.models.ConversationResponse;
import com.example.blooddonorfinder.models.GenericResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyRequestsAdapter extends RecyclerView.Adapter<MyRequestsAdapter.ViewHolder> {

    private final Context context;
    private final List<BloodRequestItem> requestList;

    public MyRequestsAdapter(Context context, List<BloodRequestItem> requestList) {
        this.context = context;
        this.requestList = requestList;
    }

    @NonNull
    @Override
    public MyRequestsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_my_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyRequestsAdapter.ViewHolder holder, int position) {
        BloodRequestItem item = requestList.get(position);

        holder.txtBloodType.setText(item.getBlood_type());
        holder.txtHospital.setText("Hospital: " + safe(item.getHospital_name()));
        holder.txtLocation.setText("Location: " + safe(item.getLocation()));
        holder.txtStatus.setText("Status: " + safe(item.getStatus()));

        String status = safe(item.getStatus()).toLowerCase();

        if (status.contains("pending")) {
            holder.txtStatus.setTextColor(Color.parseColor("#F57C00"));
        } else if (status.contains("accepted")) {
            holder.txtStatus.setTextColor(Color.parseColor("#1976D2"));
        } else if (status.contains("completed")) {
            holder.txtStatus.setTextColor(Color.parseColor("#388E3C"));
        } else {
            holder.txtStatus.setTextColor(Color.parseColor("#616161"));
        }

        boolean isLocked = status.contains("completed") || status.contains("cancelled");

        holder.btnEdit.setEnabled(!isLocked);
        holder.btnDelete.setEnabled(!isLocked);

        if (isLocked) {
            holder.btnEdit.setAlpha(0.5f);
            holder.btnDelete.setAlpha(0.5f);
        } else {
            holder.btnEdit.setAlpha(1f);
            holder.btnDelete.setAlpha(1f);
        }

        if (status.contains("accepted")) {
            holder.btnComplete.setVisibility(View.VISIBLE);
        } else {
            holder.btnComplete.setVisibility(View.GONE);
        }

        boolean canChat = status.contains("accepted") && item.getDonor_id() != null;
        holder.btnChatDonor.setVisibility(canChat ? View.VISIBLE : View.GONE);

        holder.btnEdit.setOnClickListener(v -> {
            if (isLocked) {
                Toast.makeText(context, "This request can no longer be edited.", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(context, BloodRequestActivity.class);
            intent.putExtra("is_edit_mode", true);
            intent.putExtra("request_id", item.getId());
            intent.putExtra("blood_type", item.getBlood_type());
            intent.putExtra("hospital_name", item.getHospital_name());
            intent.putExtra("location", item.getLocation());
            intent.putExtra("contact_number", item.getContact_number());
            intent.putExtra("urgency_level", item.getUrgency_level());
            intent.putExtra("notes", item.getNotes());
            context.startActivity(intent);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (isLocked) {
                Toast.makeText(context, "This request can no longer be deleted.", Toast.LENGTH_SHORT).show();
                return;
            }

            new AlertDialog.Builder(context)
                    .setTitle("Delete Request")
                    .setMessage("Are you sure you want to delete this blood request?")
                    .setPositiveButton("Delete", (dialog, which) -> deleteRequest(item.getId(), position))
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        holder.btnComplete.setOnClickListener(v -> {
            if (!status.contains("accepted")) {
                Toast.makeText(context, "Only accepted requests can be completed.", Toast.LENGTH_SHORT).show();
                return;
            }

            new AlertDialog.Builder(context)
                    .setTitle("Complete Donation")
                    .setMessage("Confirm donation completed?")
                    .setPositiveButton("Yes", (dialog, which) -> markCompleted(item, position))
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        holder.btnChatDonor.setOnClickListener(v -> openChat(item));
    }

    private void openChat(BloodRequestItem item) {
        SharedPreferences prefs = context.getSharedPreferences("user_session", Context.MODE_PRIVATE);
        int currentUserId = prefs.getInt("user_id", -1);

        RetrofitClient.getApiService().getOrCreateConversation(item.getId(), currentUserId)
                .enqueue(new Callback<ConversationResponse>() {
                    @Override
                    public void onResponse(Call<ConversationResponse> call, Response<ConversationResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            ConversationResponse.Conversation conv = response.body().getConversation();

                            Intent intent = new Intent(context, ChatActivity.class);
                            intent.putExtra("conversation_id", conv.getId());
                            intent.putExtra("current_user_id", currentUserId);
                            intent.putExtra("other_user_name", conv.getOther_user_name());
                            intent.putExtra("other_user_role", conv.getOther_user_role());
                            intent.putExtra("other_user_blood_type", conv.getOther_user_blood_type());
                            context.startActivity(intent);
                        } else {
                            Toast.makeText(context, "Unable to open chat", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ConversationResponse> call, Throwable t) {
                        Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void deleteRequest(int requestId, int position) {
        RetrofitClient.getApiService().deleteBloodRequest(requestId)
                .enqueue(new Callback<GenericResponse>() {
                    @Override
                    public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(context, response.body().getMessage(), Toast.LENGTH_LONG).show();
                            requestList.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, requestList.size());
                        } else {
                            Toast.makeText(context, "Delete failed", Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<GenericResponse> call, Throwable t) {
                        Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void markCompleted(BloodRequestItem item, int position) {
        RetrofitClient.getApiService().markCompleted(item.getId())
                .enqueue(new Callback<GenericResponse>() {
                    @Override
                    public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(context, response.body().getMessage(), Toast.LENGTH_LONG).show();
                            item.setStatus("Completed");
                            notifyItemChanged(position);
                        } else {
                            Toast.makeText(context, "Complete failed", Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<GenericResponse> call, Throwable t) {
                        Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtBloodType, txtHospital, txtLocation, txtStatus;
        Button btnEdit, btnDelete, btnComplete, btnChatDonor;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtBloodType = itemView.findViewById(R.id.txtBloodType);
            txtHospital = itemView.findViewById(R.id.txtHospital);
            txtLocation = itemView.findViewById(R.id.txtLocation);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnComplete = itemView.findViewById(R.id.btnComplete);
            btnChatDonor = itemView.findViewById(R.id.btnChatDonor);
        }
    }
}