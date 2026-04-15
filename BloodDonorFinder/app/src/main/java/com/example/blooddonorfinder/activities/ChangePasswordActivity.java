package com.example.blooddonorfinder.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.api.RetrofitClient;
import com.example.blooddonorfinder.models.GenericResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChangePasswordActivity extends AppCompatActivity {

    private EditText etCurrentPassword, etOtp, etNewPassword, etConfirmPassword;
    private TextView txtToggleCurrent, txtToggleNew, txtToggleConfirm;
    private Button btnSendOtp, btnUpdatePassword;

    private boolean currentVisible = false;
    private boolean newVisible = false;
    private boolean confirmVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etOtp = findViewById(R.id.etOtp);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        txtToggleCurrent = findViewById(R.id.txtToggleCurrent);
        txtToggleNew = findViewById(R.id.txtToggleNew);
        txtToggleConfirm = findViewById(R.id.txtToggleConfirm);

        btnSendOtp = findViewById(R.id.btnSendOtp);
        btnUpdatePassword = findViewById(R.id.btnUpdatePassword);

        setupPasswordToggles();

        btnSendOtp.setOnClickListener(v -> sendOtp());
        btnUpdatePassword.setOnClickListener(v -> verifyOtpAndChangePassword());
    }

    private void setupPasswordToggles() {
        txtToggleCurrent.setOnClickListener(v -> {
            currentVisible = !currentVisible;
            etCurrentPassword.setTransformationMethod(
                    currentVisible ? HideReturnsTransformationMethod.getInstance()
                            : PasswordTransformationMethod.getInstance()
            );
            txtToggleCurrent.setText(currentVisible ? "Hide" : "Show");
            etCurrentPassword.setSelection(etCurrentPassword.getText().length());
        });

        txtToggleNew.setOnClickListener(v -> {
            newVisible = !newVisible;
            etNewPassword.setTransformationMethod(
                    newVisible ? HideReturnsTransformationMethod.getInstance()
                            : PasswordTransformationMethod.getInstance()
            );
            txtToggleNew.setText(newVisible ? "Hide" : "Show");
            etNewPassword.setSelection(etNewPassword.getText().length());
        });

        txtToggleConfirm.setOnClickListener(v -> {
            confirmVisible = !confirmVisible;
            etConfirmPassword.setTransformationMethod(
                    confirmVisible ? HideReturnsTransformationMethod.getInstance()
                            : PasswordTransformationMethod.getInstance()
            );
            txtToggleConfirm.setText(confirmVisible ? "Hide" : "Show");
            etConfirmPassword.setSelection(etConfirmPassword.getText().length());
        });
    }

    private void sendOtp() {
        String currentPassword = etCurrentPassword.getText().toString().trim();

        if (currentPassword.isEmpty()) {
            Toast.makeText(this, "Please enter your current password first", Toast.LENGTH_LONG).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);
        String email = prefs.getString("user_email", "");

        if (userId == -1 || email.isEmpty()) {
            Toast.makeText(this, "User session not found. Please login again.", Toast.LENGTH_LONG).show();
            return;
        }

        RetrofitClient.getApiService().sendChangePasswordOtp(userId, email, currentPassword)
                .enqueue(new Callback<GenericResponse>() {
                    @Override
                    public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(ChangePasswordActivity.this,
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

                            Toast.makeText(ChangePasswordActivity.this,
                                    "Send OTP failed: " + response.code() + "\n" + errorBody,
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<GenericResponse> call, Throwable t) {
                        Toast.makeText(ChangePasswordActivity.this,
                                "Error: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void verifyOtpAndChangePassword() {
        String currentPassword = etCurrentPassword.getText().toString().trim();
        String otp = etOtp.getText().toString().trim();
        String newPassword = etNewPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (currentPassword.isEmpty() || otp.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please complete all fields", Toast.LENGTH_LONG).show();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            Toast.makeText(this, "New password and confirm password do not match", Toast.LENGTH_LONG).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);
        String email = prefs.getString("user_email", "");

        if (userId == -1 || email.isEmpty()) {
            Toast.makeText(this, "User session not found. Please login again.", Toast.LENGTH_LONG).show();
            return;
        }

        RetrofitClient.getApiService().verifyChangePasswordOtp(
                userId,
                email,
                currentPassword,
                otp,
                newPassword,
                confirmPassword
        ).enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(ChangePasswordActivity.this,
                            response.body().getMessage(),
                            Toast.LENGTH_LONG).show();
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

                    Toast.makeText(ChangePasswordActivity.this,
                            "Change password failed: " + response.code() + "\n" + errorBody,
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                Toast.makeText(ChangePasswordActivity.this,
                        "Error: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}