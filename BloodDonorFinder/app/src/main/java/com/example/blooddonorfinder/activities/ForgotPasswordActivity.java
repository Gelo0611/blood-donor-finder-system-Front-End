package com.example.blooddonorfinder.activities;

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

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText etEmail, etOtp, etNewPassword, etConfirmPassword;
    private TextView txtToggleNew, txtToggleConfirm;
    private Button btnSendOtp, btnResetPassword;

    private boolean newVisible = false;
    private boolean confirmVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        etEmail = findViewById(R.id.etEmail);
        etOtp = findViewById(R.id.etOtp);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        txtToggleNew = findViewById(R.id.txtToggleNew);
        txtToggleConfirm = findViewById(R.id.txtToggleConfirm);

        btnSendOtp = findViewById(R.id.btnSendOtp);
        btnResetPassword = findViewById(R.id.btnResetPassword);

        setupPasswordToggles();

        btnSendOtp.setOnClickListener(v -> sendOtp());
        btnResetPassword.setOnClickListener(v -> verifyOtpAndReset());
    }

    private void setupPasswordToggles() {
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
        String email = etEmail.getText().toString().trim();

        if (email.isEmpty()) {
            Toast.makeText(this, "Please enter your email first", Toast.LENGTH_LONG).show();
            return;
        }

        RetrofitClient.getApiService().sendForgotPasswordOtp(email)
                .enqueue(new Callback<GenericResponse>() {
                    @Override
                    public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(ForgotPasswordActivity.this,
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

                            Toast.makeText(ForgotPasswordActivity.this,
                                    "Failed to send OTP: " + response.code() + "\n" + errorBody,
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<GenericResponse> call, Throwable t) {
                        Toast.makeText(ForgotPasswordActivity.this,
                                "Error: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void verifyOtpAndReset() {
        String email = etEmail.getText().toString().trim();
        String otp = etOtp.getText().toString().trim();
        String newPassword = etNewPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (email.isEmpty() || otp.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please complete all fields", Toast.LENGTH_LONG).show();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            Toast.makeText(this, "Password confirmation does not match", Toast.LENGTH_LONG).show();
            return;
        }

        RetrofitClient.getApiService().verifyForgotPasswordOtp(
                email,
                otp,
                newPassword,
                confirmPassword
        ).enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(ForgotPasswordActivity.this,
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

                    Toast.makeText(ForgotPasswordActivity.this,
                            "Reset failed: " + response.code() + "\n" + errorBody,
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                Toast.makeText(ForgotPasswordActivity.this,
                        "Error: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}