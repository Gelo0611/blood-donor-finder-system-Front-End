package com.example.blooddonorfinder.activities;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.api.RetrofitClient;
import com.example.blooddonorfinder.models.RedeemRewardResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RedeemRewardActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView txtRewardInfo;
    private Button btnRedeemNow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_redeem_reward);

        btnBack = findViewById(R.id.btnBack);
        txtRewardInfo = findViewById(R.id.txtRewardInfo);
        btnRedeemNow = findViewById(R.id.btnRedeemNow);

        btnBack.setOnClickListener(v -> finish());
        btnRedeemNow.setOnClickListener(v -> redeemReward());
    }

    private void redeemReward() {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", 0);
        int localPoints = prefs.getInt("donor_points", 0);

        if (userId == 0) {
            Toast.makeText(this, "User session not found", Toast.LENGTH_LONG).show();
            return;
        }

        btnRedeemNow.setEnabled(false);

        RetrofitClient.getApiService().redeemReward(userId).enqueue(new Callback<RedeemRewardResponse>() {
            @Override
            public void onResponse(Call<RedeemRewardResponse> call, Response<RedeemRewardResponse> response) {
                btnRedeemNow.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(RedeemRewardActivity.this, response.body().getMessage(), Toast.LENGTH_LONG).show();

                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putInt("donor_points", response.body().getDonorPoints());
                    editor.apply();

                    finish();
                } else {
                    String errorBody = "";
                    try {
                        if (response.errorBody() != null) {
                            errorBody = response.errorBody().string();
                        }
                    } catch (Exception e) {
                        errorBody = e.getMessage();
                    }

                    new AlertDialog.Builder(RedeemRewardActivity.this)
                            .setTitle("Redeem Failed")
                            .setMessage(
                                    "HTTP Code: " + response.code() + "\n\n" +
                                            "Local App Points: " + localPoints + "\n\n" +
                                            "Server Response:\n" + errorBody
                            )
                            .setPositiveButton("OK", null)
                            .show();
                }
            }

            @Override
            public void onFailure(Call<RedeemRewardResponse> call, Throwable t) {
                btnRedeemNow.setEnabled(true);

                new AlertDialog.Builder(RedeemRewardActivity.this)
                        .setTitle("Redeem Error")
                        .setMessage("Network / Request Error:\n" + t.getMessage())
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }
}