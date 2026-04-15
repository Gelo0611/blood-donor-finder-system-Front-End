package com.example.blooddonorfinder.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.MainActivity;
import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.api.RetrofitClient;
import com.example.blooddonorfinder.models.GenericResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VerifyOtpActivity extends AppCompatActivity {

    private TextView txtEmailDisplay, txtResendOtp;
    private EditText etOtp;
    private Button btnVerifyOtp;

    private String email = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_otp);

        txtEmailDisplay = findViewById(R.id.txtEmailDisplay);
        txtResendOtp = findViewById(R.id.txtResendOtp);
        etOtp = findViewById(R.id.etOtp);
        btnVerifyOtp = findViewById(R.id.btnVerifyOtp);

        if (getIntent() != null && getIntent().hasExtra("email")) {
            email = getIntent().getStringExtra("email");
            if (email == null) {
                email = "";
            }
        }

        txtEmailDisplay.setText("OTP sent to: " + email);

        btnVerifyOtp.setOnClickListener(v -> verifyOtp());
        txtResendOtp.setOnClickListener(v -> resendOtp());
    }

    private void verifyOtp() {
        String otp = etOtp.getText().toString().trim();

        if (email.isEmpty()) {
            Toast.makeText(this, "Email not found.", Toast.LENGTH_LONG).show();
            return;
        }

        if (otp.isEmpty()) {
            Toast.makeText(this, "Please enter the OTP code.", Toast.LENGTH_LONG).show();
            return;
        }

        if (otp.length() != 6) {
            Toast.makeText(this, "OTP must be 6 digits.", Toast.LENGTH_LONG).show();
            return;
        }

        RetrofitClient.getApiService().verifyRegisterOtp(email, otp)
                .enqueue(new Callback<GenericResponse>() {
                    @Override
                    public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(VerifyOtpActivity.this,
                                    response.body().getMessage(),
                                    Toast.LENGTH_LONG).show();

                            Intent intent = new Intent(VerifyOtpActivity.this, MainActivity.class);
                            intent.putExtra("registered_email", email);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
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

                            Log.e("OTP_VERIFY", "Code: " + response.code() + " Body: " + errorBody);

                            Toast.makeText(VerifyOtpActivity.this,
                                    "OTP verification failed: " + response.code() + "\n" + errorBody,
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<GenericResponse> call, Throwable t) {
                        Log.e("OTP_VERIFY", "Failure: " + t.getMessage());
                        Toast.makeText(VerifyOtpActivity.this,
                                "Error: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void resendOtp() {
        if (email.isEmpty()) {
            Toast.makeText(this, "Email not found.", Toast.LENGTH_LONG).show();
            return;
        }

        RetrofitClient.getApiService().sendRegisterOtp(email)
                .enqueue(new Callback<GenericResponse>() {
                    @Override
                    public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(VerifyOtpActivity.this,
                                    response.body().getMessage(),
                                    Toast.LENGTH_LONG).show();
                        } else {
                            String errorBody = "";
                            try {
                                if (response.errorBody() != null) {
                                    errorBody = response.errorBody().string();
                                }
                            } catch (Exception e) {
                                errorBody = e.getMessage();
                            }

                            Log.e("OTP_RESEND", "Code: " + response.code() + " Body: " + errorBody);

                            Toast.makeText(VerifyOtpActivity.this,
                                    "Failed to resend OTP: " + response.code() + "\n" + errorBody,
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<GenericResponse> call, Throwable t) {
                        Log.e("OTP_RESEND", "Failure: " + t.getMessage());
                        Toast.makeText(VerifyOtpActivity.this,
                                "Error: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}