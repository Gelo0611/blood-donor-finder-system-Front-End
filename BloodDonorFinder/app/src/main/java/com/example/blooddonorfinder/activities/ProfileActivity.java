package com.example.blooddonorfinder.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.MainActivity;
import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.api.RetrofitClient;
import com.example.blooddonorfinder.models.GenericResponse;
import com.example.blooddonorfinder.models.LoginResponse;
import com.example.blooddonorfinder.models.User;
import com.example.blooddonorfinder.utils.ProfileImageHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private TextView txtName, txtEmail, txtRole, txtBlood, txtPhone, txtLocation, txtStatus, txtAvailability;
    private Button btnChangePassword, btnLogout, btnEditPhone;

    private TextView txtRoleBadge, txtPointsBadge, txtDonorPoints, txtDonorRank, btnEditPhoto;
    private ImageView imgProfile;
    private android.widget.LinearLayout layoutDonationProgress;

    private ActivityResultLauncher<String> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initViews();
        setupImagePicker();
        setupListeners();
        loadUserDataFromPrefs();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserDataFromPrefs();
        refreshUserProfileLive();
    }

    private void initViews() {
        txtName = findViewById(R.id.txtName);
        txtEmail = findViewById(R.id.txtEmail);
        txtRole = findViewById(R.id.txtRole);
        txtBlood = findViewById(R.id.txtBlood);
        txtPhone = findViewById(R.id.txtPhone);
        txtLocation = findViewById(R.id.txtLocation);
        txtStatus = findViewById(R.id.txtStatus);
        txtAvailability = findViewById(R.id.txtAvailability);

        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnLogout = findViewById(R.id.btnLogout);
        btnEditPhone = findViewById(R.id.btnEditPhone);

        txtRoleBadge = findOptionalTextView(R.id.txtRoleBadge);
        txtPointsBadge = findOptionalTextView(R.id.txtPointsBadge);
        txtDonorPoints = findOptionalTextView(R.id.txtDonorPoints);
        txtDonorRank = findOptionalTextView(R.id.txtDonorRank);
        btnEditPhoto = findOptionalTextView(R.id.btnEditPhoto);
        imgProfile = findOptionalImageView(R.id.imgProfile);
        layoutDonationProgress = findViewById(R.id.layoutDonationProgress);
    }

    private void setupImagePicker() {
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        uploadProfilePicture(uri);
                    }
                }
        );
    }

    private void setupListeners() {
        btnLogout.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
            prefs.edit().clear().apply();

            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnChangePassword.setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, ChangePasswordActivity.class)));

        btnEditPhone.setOnClickListener(v -> showEditPhoneDialog());

        if (btnEditPhoto != null) {
            btnEditPhoto.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        }

        if (imgProfile != null) {
            imgProfile.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        }
    }

    private void refreshUserProfileLive() {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        if (userId == -1) {
            loadUserDataFromPrefs();
            return;
        }

        RetrofitClient.getApiService().getUserProfile(userId)
                .enqueue(new Callback<LoginResponse>() {
                    @Override
                    public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().getUser() != null) {
                            User user = response.body().getUser();

                            SharedPreferences.Editor editor = prefs.edit();
                            editor.putString("user_name", user.getName());
                            editor.putString("user_email", user.getEmail());
                            editor.putString("user_role", user.getRole());
                            editor.putString("blood_type", user.getBlood_type());
                            editor.putString("phone", user.getPhone());
                            editor.putString("location", user.getLocation());
                            editor.putString("account_status", user.getAccount_status());
                            editor.putBoolean("availability", user.isAvailability());
                            editor.putInt("donor_points", user.getDonor_points());

                            if (user.getProfile_picture() != null && !user.getProfile_picture().trim().isEmpty()) {
                                editor.putString("profile_picture", user.getProfile_picture());
                            }

                            editor.apply();
                        }

                        loadUserDataFromPrefs();
                    }

                    @Override
                    public void onFailure(Call<LoginResponse> call, Throwable t) {
                        loadUserDataFromPrefs();
                    }
                });
    }

    private void loadUserDataFromPrefs() {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);

        String name = prefs.getString("user_name", "N/A");
        String email = prefs.getString("user_email", "N/A");
        String role = prefs.getString("user_role", "N/A");
        String status = prefs.getString("account_status", "N/A");
        boolean availability = prefs.getBoolean("availability", false);
        String blood = prefs.getString("blood_type", "N/A");
        String phone = prefs.getString("phone", "N/A");
        String location = prefs.getString("location", "N/A");
        int donorPoints = prefs.getInt("donor_points", 0);

        String formattedRole = capitalizeFirst(role);
        String availabilityText = availability ? "Available" : "Not Available";
        String donorRank = getDonorRank(donorPoints);
        boolean isDonor = role != null && role.equalsIgnoreCase("donor");

        txtName.setText(name);
        txtEmail.setText(email);
        txtRole.setText("Role: " + formattedRole);
        txtBlood.setText("Blood Type: " + blood);
        txtPhone.setText("Phone: " + phone);
        txtLocation.setText("Location: " + location);
        txtStatus.setText("Status: " + status);
        txtAvailability.setText("Availability: " + availabilityText);

        if (txtRoleBadge != null) {
            txtRoleBadge.setText(formattedRole);
        }

        if (txtPointsBadge != null) {
            if (isDonor) {
                txtPointsBadge.setText("Points: " + donorPoints);
                txtPointsBadge.setVisibility(View.VISIBLE);
            } else {
                txtPointsBadge.setVisibility(View.GONE);
            }
        }

        if (txtDonorPoints != null) {
            txtDonorPoints.setText(String.valueOf(donorPoints));
        }

        if (txtDonorRank != null) {
            txtDonorRank.setText(donorRank);
        }

        if (layoutDonationProgress != null) {
            layoutDonationProgress.setVisibility(isDonor ? View.VISIBLE : View.GONE);
        }

        if (imgProfile != null) {
            ProfileImageHelper.loadProfilePicture(this, imgProfile);
        }
    }

    private void uploadProfilePicture(Uri imageUri) {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        if (userId == -1) {
            Toast.makeText(this, "User session not found. Please login again.", Toast.LENGTH_LONG).show();
            return;
        }

        if (imgProfile != null) {
            imgProfile.setImageURI(imageUri);
        }

        try {
            File imageFile = uriToFile(imageUri, getSafeFileName(imageUri));

            RequestBody userIdBody = RequestBody.create(
                    MediaType.parse("text/plain"),
                    String.valueOf(userId)
            );

            RequestBody imageRequestBody = RequestBody.create(
                    MediaType.parse("image/*"),
                    imageFile
            );

            MultipartBody.Part imagePart = MultipartBody.Part.createFormData(
                    "image",
                    imageFile.getName(),
                    imageRequestBody
            );

            RetrofitClient.getApiService().uploadProfilePicture(userIdBody, imagePart)
                    .enqueue(new Callback<GenericResponse>() {
                        @Override
                        public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                            if (response.isSuccessful() && response.body() != null) {

                                android.util.Log.d("UPLOAD_DEBUG", "message=" + response.body().getMessage());
                                android.util.Log.d("UPLOAD_DEBUG", "profile_picture=" + response.body().getProfilePicture());

                                String newProfilePicture = response.body().getProfilePicture();

                                if (newProfilePicture != null && !newProfilePicture.trim().isEmpty()) {
                                    prefs.edit().putString("profile_picture", newProfilePicture).apply();
                                    ProfileImageHelper.saveProfilePicture(ProfileActivity.this, newProfilePicture);

                                    if (imgProfile != null) {
                                        imgProfile.setImageDrawable(null);
                                        ProfileImageHelper.loadProfilePictureFromPath(ProfileActivity.this, imgProfile, newProfilePicture);
                                    }
                                }

                                Toast.makeText(ProfileActivity.this,
                                        response.body().getMessage(),
                                        Toast.LENGTH_LONG).show();

                                refreshUserProfileLive();

                            } else {
                                String errorBody = "";
                                try {
                                    if (response.errorBody() != null) {
                                        errorBody = response.errorBody().string();
                                    }
                                } catch (Exception e) {
                                    errorBody = e.getMessage();
                                }

                                Toast.makeText(ProfileActivity.this,
                                        "Upload failed: " + response.code() + "\n" + errorBody,
                                        Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<GenericResponse> call, Throwable t) {
                            Toast.makeText(ProfileActivity.this,
                                    "Error: " + t.getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    });

        } catch (Exception e) {
            Toast.makeText(this, "Failed to prepare image: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showEditPhoneDialog() {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);
        String currentPhone = prefs.getString("phone", "");

        if (userId == -1) {
            Toast.makeText(this, "User session not found. Please login again.", Toast.LENGTH_LONG).show();
            return;
        }

        final EditText input = new EditText(this);
        input.setHint("Enter new phone number");
        input.setText(currentPhone);
        input.setSelection(input.getText().length());

        new AlertDialog.Builder(this)
                .setTitle("Edit Phone Number")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newPhone = input.getText().toString().trim();

                    if (newPhone.isEmpty()) {
                        Toast.makeText(this, "Phone number cannot be empty", Toast.LENGTH_LONG).show();
                        return;
                    }

                    RetrofitClient.getApiService().updatePhoneNumber(userId, newPhone)
                            .enqueue(new Callback<GenericResponse>() {
                                @Override
                                public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                                    if (response.isSuccessful() && response.body() != null) {
                                        prefs.edit().putString("phone", newPhone).apply();
                                        loadUserDataFromPrefs();
                                        refreshUserProfileLive();
                                        Toast.makeText(ProfileActivity.this,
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

                                        Toast.makeText(ProfileActivity.this,
                                                "Failed to update phone: " + response.code() + "\n" + errorBody,
                                                Toast.LENGTH_LONG).show();
                                    }
                                }

                                @Override
                                public void onFailure(Call<GenericResponse> call, Throwable t) {
                                    Toast.makeText(ProfileActivity.this,
                                            "Error: " + t.getMessage(),
                                            Toast.LENGTH_LONG).show();
                                }
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private File uriToFile(Uri uri, String fileName) throws Exception {
        InputStream inputStream = getContentResolver().openInputStream(uri);
        File tempFile = new File(getCacheDir(), fileName);
        FileOutputStream outputStream = new FileOutputStream(tempFile);

        byte[] buffer = new byte[4096];
        int read;

        while ((read = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, read);
        }

        outputStream.flush();
        outputStream.close();
        inputStream.close();

        return tempFile;
    }

    private String getSafeFileName(Uri uri) {
        String result = "profile_image_" + System.currentTimeMillis() + ".jpg";

        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        if (cursor != null) {
            int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            if (cursor.moveToFirst() && nameIndex >= 0) {
                String originalName = cursor.getString(nameIndex);
                if (originalName != null && !originalName.trim().isEmpty()) {
                    result = originalName;
                }
            }
            cursor.close();
        }

        return result;
    }

    private TextView findOptionalTextView(int id) {
        try {
            return findViewById(id);
        } catch (Exception e) {
            return null;
        }
    }

    private ImageView findOptionalImageView(int id) {
        try {
            return findViewById(id);
        } catch (Exception e) {
            return null;
        }
    }

    private String getDonorRank(int points) {
        if (points >= 150) return "Hero Donor";
        if (points >= 100) return "Elite Donor";
        if (points >= 60) return "Blood Champion";
        if (points >= 30) return "Lifesaver";
        if (points >= 10) return "Active Donor";
        return "New Donor";
    }

    private String capitalizeFirst(String text) {
        if (text == null || text.trim().isEmpty()) return "N/A";
        text = text.trim();
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }
}