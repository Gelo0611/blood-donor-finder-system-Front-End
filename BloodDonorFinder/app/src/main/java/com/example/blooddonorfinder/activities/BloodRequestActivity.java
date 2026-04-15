package com.example.blooddonorfinder.activities;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.api.RetrofitClient;
import com.example.blooddonorfinder.models.GenericResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BloodRequestActivity extends AppCompatActivity {

    private Spinner spinnerBloodType, spinnerUrgency;
    private EditText etHospital, etLocation, etContactNumber, etNotes;
    private Button btnSubmitRequest, btnDeleteRequest;
    private TextView txtFormMode, txtFormSubtitle;

    private boolean isEditMode = false;
    private int requestId = -1;

    private final String[] bloodTypes = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
    private final String[] urgencyLevels = {"Low", "Medium", "High", "Critical"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blood_request);

        initViews();
        setupSpinners();
        readIntentData();
        setupListeners();
    }

    private void initViews() {
        spinnerBloodType = findViewById(R.id.spinnerBloodType);
        spinnerUrgency = findViewById(R.id.spinnerUrgency);
        etHospital = findViewById(R.id.etHospital);
        etLocation = findViewById(R.id.etLocation);
        etContactNumber = findViewById(R.id.etContactNumber);
        etNotes = findViewById(R.id.etNotes);
        btnSubmitRequest = findViewById(R.id.btnSubmitRequest);
        btnDeleteRequest = findViewById(R.id.btnDeleteRequest);
        txtFormMode = findViewById(R.id.txtFormMode);
        txtFormSubtitle = findViewById(R.id.txtFormSubtitle);
    }

    private void setupSpinners() {
        ArrayAdapter<String> bloodAdapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_item_dark,
                bloodTypes
        );
        bloodAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item_dark);
        spinnerBloodType.setAdapter(bloodAdapter);

        ArrayAdapter<String> urgencyAdapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_item_dark,
                urgencyLevels
        );
        urgencyAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item_dark);
        spinnerUrgency.setAdapter(urgencyAdapter);
    }

    private void readIntentData() {
        if (getIntent() == null) return;

        isEditMode = getIntent().getBooleanExtra("is_edit_mode", false);
        requestId = getIntent().getIntExtra("request_id", -1);

        String bloodType = getIntent().getStringExtra("blood_type");
        String hospital = getIntent().getStringExtra("hospital_name");
        String location = getIntent().getStringExtra("location");
        String contactNumber = getIntent().getStringExtra("contact_number");
        String urgency = getIntent().getStringExtra("urgency_level");
        String notes = getIntent().getStringExtra("notes");

        if (isEditMode) {
            txtFormMode.setText("Edit Blood Request");
            txtFormSubtitle.setText("Update or delete your existing request");
            btnSubmitRequest.setText("Update Blood Request");
            btnDeleteRequest.setVisibility(View.VISIBLE);

            setSpinnerValue(spinnerBloodType, bloodTypes, bloodType);
            setSpinnerValue(spinnerUrgency, urgencyLevels, urgency);

            etHospital.setText(safeText(hospital));
            etLocation.setText(safeText(location));
            etContactNumber.setText(safeText(contactNumber));
            etNotes.setText(safeText(notes));
        } else {
            btnDeleteRequest.setVisibility(View.GONE);
        }
    }

    private void setupListeners() {
        btnSubmitRequest.setOnClickListener(v -> {
            if (isEditMode) {
                updateBloodRequest();
            } else {
                submitBloodRequest();
            }
        });

        btnDeleteRequest.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void submitBloodRequest() {
        String bloodType = spinnerBloodType.getSelectedItem().toString();
        String hospital = etHospital.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String contactNumber = etContactNumber.getText().toString().trim();
        String urgency = spinnerUrgency.getSelectedItem().toString();
        String notes = etNotes.getText().toString().trim();

        if (!validateFields(hospital, location, contactNumber)) return;

        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        int requesterId = prefs.getInt("user_id", -1);

        if (requesterId == -1) {
            Toast.makeText(this, "User session not found. Please login again.", Toast.LENGTH_LONG).show();
            return;
        }

        RetrofitClient.getApiService().createBloodRequest(
                requesterId,
                bloodType,
                hospital,
                location,
                contactNumber,
                urgency,
                notes
        ).enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(BloodRequestActivity.this,
                            response.body().getMessage(),
                            Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    showRequestError("Request failed", response);
                }
            }

            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                Toast.makeText(BloodRequestActivity.this,
                        "Error: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateBloodRequest() {
        String bloodType = spinnerBloodType.getSelectedItem().toString();
        String hospital = etHospital.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String contactNumber = etContactNumber.getText().toString().trim();
        String urgency = spinnerUrgency.getSelectedItem().toString();
        String notes = etNotes.getText().toString().trim();

        if (!validateFields(hospital, location, contactNumber)) return;

        if (requestId == -1) {
            Toast.makeText(this, "Request ID not found.", Toast.LENGTH_LONG).show();
            return;
        }

        RetrofitClient.getApiService().updateBloodRequest(
                requestId,
                bloodType,
                hospital,
                location,
                contactNumber,
                urgency,
                notes
        ).enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(BloodRequestActivity.this,
                            response.body().getMessage(),
                            Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    showRequestError("Update failed", response);
                }
            }

            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                Toast.makeText(BloodRequestActivity.this,
                        "Error: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void deleteBloodRequest() {
        if (requestId == -1) {
            Toast.makeText(this, "Request ID not found.", Toast.LENGTH_LONG).show();
            return;
        }

        RetrofitClient.getApiService().deleteBloodRequest(requestId)
                .enqueue(new Callback<GenericResponse>() {
                    @Override
                    public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(BloodRequestActivity.this,
                                    response.body().getMessage(),
                                    Toast.LENGTH_LONG).show();
                            finish();
                        } else {
                            showRequestError("Delete failed", response);
                        }
                    }

                    @Override
                    public void onFailure(Call<GenericResponse> call, Throwable t) {
                        Toast.makeText(BloodRequestActivity.this,
                                "Error: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Blood Request")
                .setMessage("Are you sure you want to delete this request?")
                .setPositiveButton("Delete", (dialog, which) -> deleteBloodRequest())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private boolean validateFields(String hospital, String location, String contactNumber) {
        if (hospital.isEmpty() || location.isEmpty() || contactNumber.isEmpty()) {
            Toast.makeText(this, "Please complete all required fields", Toast.LENGTH_LONG).show();
            return false;
        }
        return true;
    }

    private void setSpinnerValue(Spinner spinner, String[] values, String selectedValue) {
        if (selectedValue == null) return;

        for (int i = 0; i < values.length; i++) {
            if (values[i].equalsIgnoreCase(selectedValue)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private String safeText(String value) {
        return value == null ? "" : value;
    }

    private void showRequestError(String prefix, Response<GenericResponse> response) {
        String errorBody = "";
        try {
            if (response.errorBody() != null) {
                errorBody = response.errorBody().string();
            }
        } catch (Exception e) {
            errorBody = e.getMessage();
        }

        Toast.makeText(BloodRequestActivity.this,
                prefix + ": " + response.code() + "\n" + errorBody,
                Toast.LENGTH_LONG).show();
    }
}