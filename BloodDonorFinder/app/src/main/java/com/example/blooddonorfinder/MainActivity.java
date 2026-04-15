package com.example.blooddonorfinder;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.activities.DonorDashboardActivity;
import com.example.blooddonorfinder.activities.PendingDashboardActivity;
import com.example.blooddonorfinder.activities.RegisterActivity;
import com.example.blooddonorfinder.activities.RejectedDashboardActivity;
import com.example.blooddonorfinder.activities.RequesterDashboardActivity;
import com.example.blooddonorfinder.api.RetrofitClient;
import com.example.blooddonorfinder.models.LoginResponse;
import com.example.blooddonorfinder.activities.ForgotPasswordActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;
    CheckBox cbAgree;
    TextView txtTerms, txtPrivacy;
    TextView txtTogglePassword;
    TextView txtGoRegister;
    TextView txtForgotPassword;

    boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        cbAgree = findViewById(R.id.cbAgree);
        txtTerms = findViewById(R.id.txtTerms);
        txtPrivacy = findViewById(R.id.txtPrivacy);
        txtTogglePassword = findViewById(R.id.txtTogglePassword);
        txtGoRegister = findViewById(R.id.txtGoRegister);
        txtForgotPassword = findViewById(R.id.txtForgotPassword);

        txtTerms.setOnClickListener(v -> showTermsDialog());
        txtPrivacy.setOnClickListener(v -> showPrivacyDialog());

        txtTogglePassword.setOnClickListener(v -> {
            if (isPasswordVisible) {
                etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                txtTogglePassword.setText("Show");
                isPasswordVisible = false;
            } else {
                etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                txtTogglePassword.setText("Hide");
                isPasswordVisible = true;
            }

            etPassword.setSelection(etPassword.getText().length());
        });

        txtForgotPassword.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ForgotPasswordActivity.class)));

        txtGoRegister.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, RegisterActivity.class)));

        String registeredEmail = getIntent().getStringExtra("registered_email");
        if (registeredEmail != null && !registeredEmail.isEmpty()) {
            etEmail.setText(registeredEmail);
        }

        btnLogin.setOnClickListener(v -> {
            if (!cbAgree.isChecked()) {
                Toast.makeText(
                        MainActivity.this,
                        "Please read and agree to the Terms & Conditions and Privacy Policy.",
                        Toast.LENGTH_LONG
                ).show();
                return;
            }
            loginUser();
        });
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        RetrofitClient.getApiService().login(email, password).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getUser() != null) {
                    LoginResponse loginResponse = response.body();
                    String status = loginResponse.getAccount_status();

                    SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
                    prefs.edit()
                            .putInt("user_id", loginResponse.getUser().getId())
                            .putString("user_role", loginResponse.getUser().getRole())
                            .putString("account_status", loginResponse.getAccount_status())
                            .putString("user_name", loginResponse.getUser().getName())
                            .putString("user_email", loginResponse.getUser().getEmail())
                            .putBoolean("availability", loginResponse.getUser().isAvailability())
                            .putString("blood_type", loginResponse.getUser().getBlood_type())
                            .putString("phone", loginResponse.getUser().getPhone())
                            .putString("location", loginResponse.getUser().getLocation())
                            .putInt("donor_points", loginResponse.getUser().getDonor_points())
                            .putString("profile_picture", loginResponse.getUser().getProfile_picture())
                            .apply();

                    Toast.makeText(MainActivity.this, loginResponse.getMessage(), Toast.LENGTH_SHORT).show();

                    if ("Approved".equalsIgnoreCase(status)) {
                        String role = loginResponse.getUser().getRole();

                        if ("donor".equalsIgnoreCase(role)) {
                            startActivity(new Intent(MainActivity.this, DonorDashboardActivity.class));
                        } else if ("requester".equalsIgnoreCase(role)) {
                            startActivity(new Intent(MainActivity.this, RequesterDashboardActivity.class));
                        } else {
                            Toast.makeText(MainActivity.this, "Unknown role: " + role, Toast.LENGTH_SHORT).show();
                            return;
                        }
                    } else if ("Pending".equalsIgnoreCase(status)) {
                        startActivity(new Intent(MainActivity.this, PendingDashboardActivity.class));
                    } else if ("Rejected".equalsIgnoreCase(status)) {
                        startActivity(new Intent(MainActivity.this, RejectedDashboardActivity.class));
                    } else {
                        Toast.makeText(MainActivity.this, "Unknown account status: " + status, Toast.LENGTH_LONG).show();
                        return;
                    }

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

                    Toast.makeText(
                            MainActivity.this,
                            "Login failed: " + response.code() + "\n" + errorBody,
                            Toast.LENGTH_LONG
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.toString(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showTermsDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Terms & Conditions");
        builder.setMessage(
                "1. Users must provide accurate information during registration.\n\n" +
                        "2. Uploaded ID, selfie, and blood type test result are required for verification.\n\n" +
                        "3. The system is only for blood donation matching and communication.\n\n" +
                        "4. Admin has the right to approve or reject accounts.\n\n" +
                        "5. Misuse of the system may result in account rejection or restriction."
        );
        builder.setPositiveButton("Close", null);
        builder.show();
    }

    private void showPrivacyDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Privacy Policy");
        builder.setMessage(
                "1. Personal data such as name, email, phone number, role, blood type, ID image, selfie, blood type test result, and profile picture are collected for verification and matching purposes.\n\n" +
                        "2. Uploaded information is only used within the Blood Donor Finder system.\n\n" +
                        "3. The admin reviews user documents manually for approval.\n\n" +
                        "4. User data will not be shared outside the system without authorization.\n\n" +
                        "5. By using the app, you consent to the storage and processing of your data for system functionality."
        );
        builder.setPositiveButton("Close", null);
        builder.show();
    }
}