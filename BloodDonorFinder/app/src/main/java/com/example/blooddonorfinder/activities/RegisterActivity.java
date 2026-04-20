package com.example.blooddonorfinder.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonorfinder.MainActivity;
import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.api.RetrofitClient;
import com.example.blooddonorfinder.models.RegisterResponse;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    EditText etFirstName, etMiddleName, etLastName, etSuffix, etAge;
    EditText etEmail, etPassword, etPhone, etLocation;
    Spinner spinnerRole, spinnerBloodType;
    TextView txtTogglePassword, txtIdSelected, txtSelfieSelected, txtBloodTestSelected, txtGoLogin, txtDonorRules, txtTerms, txtPrivacy;
    CheckBox cbAgree, cbDonorEligibility;
    Button btnPickId, btnPickSelfie, btnPickBloodTest, btnRegister;

    boolean isPasswordVisible = false;
    Uri idImageUri = null;
    Uri selfieImageUri = null;
    Uri bloodTestImageUri = null;

    ActivityResultLauncher<String> pickIdLauncher;
    ActivityResultLauncher<String> pickSelfieLauncher;
    ActivityResultLauncher<String> pickBloodTestLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etFirstName = findViewById(R.id.etFirstName);
        etMiddleName = findViewById(R.id.etMiddleName);
        etLastName = findViewById(R.id.etLastName);
        etSuffix = findViewById(R.id.etSuffix);
        etAge = findViewById(R.id.etAge);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etPhone = findViewById(R.id.etPhone);
        etLocation = findViewById(R.id.etLocation);

        spinnerRole = findViewById(R.id.spinnerRole);
        spinnerBloodType = findViewById(R.id.spinnerBloodType);

        txtTogglePassword = findViewById(R.id.txtTogglePassword);
        txtIdSelected = findViewById(R.id.txtIdSelected);
        txtSelfieSelected = findViewById(R.id.txtSelfieSelected);
        txtBloodTestSelected = findViewById(R.id.txtBloodTestSelected);
        txtGoLogin = findViewById(R.id.txtGoLogin);
        txtDonorRules = findViewById(R.id.txtDonorRules);
        txtTerms = findViewById(R.id.txtTerms);
        txtPrivacy = findViewById(R.id.txtPrivacy);

        cbAgree = findViewById(R.id.cbAgree);
        cbDonorEligibility = findViewById(R.id.cbDonorEligibility);

        btnPickId = findViewById(R.id.btnPickId);
        btnPickSelfie = findViewById(R.id.btnPickSelfie);
        btnPickBloodTest = findViewById(R.id.btnPickBloodTest);
        btnRegister = findViewById(R.id.btnRegister);

        setupSpinners();
        setupPasswordToggle();
        setupImagePickers();
        setupRoleBehavior();

        txtTerms.setOnClickListener(v -> showTermsDialog());
        txtPrivacy.setOnClickListener(v -> showPrivacyDialog());
        txtDonorRules.setOnClickListener(v -> showDonorEligibilityDialog());

        btnPickId.setOnClickListener(v -> pickIdLauncher.launch("image/*"));
        btnPickSelfie.setOnClickListener(v -> pickSelfieLauncher.launch("image/*"));
        btnPickBloodTest.setOnClickListener(v -> pickBloodTestLauncher.launch("image/*"));

        txtGoLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, MainActivity.class));
            finish();
        });

        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void setupSpinners() {
        String[] roles = {"donor", "requester"};
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_item_dark,
                roles
        );
        roleAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item_dark);
        spinnerRole.setAdapter(roleAdapter);

        String[] bloodTypes = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        ArrayAdapter<String> bloodAdapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_item_dark,
                bloodTypes
        );
        bloodAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item_dark);
        spinnerBloodType.setAdapter(bloodAdapter);
    }

    private void setupRoleBehavior() {
        spinnerRole.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String selectedRole = spinnerRole.getSelectedItem().toString();

                if ("donor".equalsIgnoreCase(selectedRole)) {
                    txtDonorRules.setVisibility(View.VISIBLE);
                    cbDonorEligibility.setVisibility(View.VISIBLE);
                } else {
                    txtDonorRules.setVisibility(View.GONE);
                    cbDonorEligibility.setVisibility(View.GONE);
                    cbDonorEligibility.setChecked(false);
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
    }

    private void setupPasswordToggle() {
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
    }

    private void setupImagePickers() {
        pickIdLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        idImageUri = uri;
                        txtIdSelected.setText(getFileName(uri));
                    }
                }
        );

        pickSelfieLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selfieImageUri = uri;
                        txtSelfieSelected.setText(getFileName(uri));
                    }
                }
        );

        pickBloodTestLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        bloodTestImageUri = uri;
                        txtBloodTestSelected.setText(getFileName(uri));
                    }
                }
        );
    }

    private void registerUser() {
        String firstName = etFirstName.getText().toString().trim();
        String middleName = etMiddleName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String suffix = etSuffix.getText().toString().trim();
        String age = etAge.getText().toString().trim();

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String role = spinnerRole.getSelectedItem().toString();
        String bloodType = spinnerBloodType.getSelectedItem().toString();
        String phone = etPhone.getText().toString().trim();
        String location = etLocation.getText().toString().trim();

        if (firstName.isEmpty() || lastName.isEmpty() || age.isEmpty() || email.isEmpty() || password.isEmpty() || phone.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "Please complete all required fields", Toast.LENGTH_LONG).show();
            return;
        }

        if (!age.matches("\\d+")) {
            Toast.makeText(this, "Age must be a valid number", Toast.LENGTH_LONG).show();
            return;
        }

        int ageValue = Integer.parseInt(age);
        if (ageValue < 18) {
            Toast.makeText(this, "Age must be at least 18 years old", Toast.LENGTH_LONG).show();
            return;
        }

        if (!isValidPassword(password)) {
            Toast.makeText(this, "Password must be 8+ characters, with 1 capital letter and 1 special character", Toast.LENGTH_LONG).show();
            return;
        }

        if (!cbAgree.isChecked()) {
            Toast.makeText(this, "Please agree to the Terms & Privacy Policy", Toast.LENGTH_LONG).show();
            return;
        }

        if ("donor".equalsIgnoreCase(role) && !cbDonorEligibility.isChecked()) {
            Toast.makeText(this, "Please read and confirm the donor eligibility requirements", Toast.LENGTH_LONG).show();
            return;
        }

        if (idImageUri == null) {
            Toast.makeText(this, "Please select an ID image", Toast.LENGTH_LONG).show();
            return;
        }

        if (selfieImageUri == null) {
            Toast.makeText(this, "Please select a selfie image", Toast.LENGTH_LONG).show();
            return;
        }

        if (bloodTestImageUri == null) {
            Toast.makeText(this, "Please select a blood type test result image", Toast.LENGTH_LONG).show();
            return;
        }

        try {
            File idFile = uriToFile(idImageUri, "id_image.jpg");
            File selfieFile = uriToFile(selfieImageUri, "selfie_image.jpg");
            File bloodTestFile = uriToFile(bloodTestImageUri, "blood_type_test_result.jpg");

            RequestBody firstNameBody = RequestBody.create(MediaType.parse("text/plain"), firstName);
            RequestBody middleNameBody = RequestBody.create(MediaType.parse("text/plain"), middleName);
            RequestBody lastNameBody = RequestBody.create(MediaType.parse("text/plain"), lastName);
            RequestBody suffixBody = RequestBody.create(MediaType.parse("text/plain"), suffix);
            RequestBody ageBody = RequestBody.create(MediaType.parse("text/plain"), age);

            RequestBody emailBody = RequestBody.create(MediaType.parse("text/plain"), email);
            RequestBody passwordBody = RequestBody.create(MediaType.parse("text/plain"), password);
            RequestBody roleBody = RequestBody.create(MediaType.parse("text/plain"), role);
            RequestBody bloodTypeBody = RequestBody.create(MediaType.parse("text/plain"), bloodType);
            RequestBody phoneBody = RequestBody.create(MediaType.parse("text/plain"), phone);
            RequestBody locationBody = RequestBody.create(MediaType.parse("text/plain"), location);

            RequestBody idRequestBody = RequestBody.create(MediaType.parse("image/*"), idFile);
            MultipartBody.Part idPart = MultipartBody.Part.createFormData("id_image", idFile.getName(), idRequestBody);

            RequestBody selfieRequestBody = RequestBody.create(MediaType.parse("image/*"), selfieFile);
            MultipartBody.Part selfiePart = MultipartBody.Part.createFormData("selfie_image", selfieFile.getName(), selfieRequestBody);

            RequestBody bloodTestRequestBody = RequestBody.create(MediaType.parse("image/*"), bloodTestFile);
            MultipartBody.Part bloodTestPart = MultipartBody.Part.createFormData("blood_type_test_result", bloodTestFile.getName(), bloodTestRequestBody);

            RetrofitClient.getApiService().register(
                    firstNameBody,
                    middleNameBody,
                    lastNameBody,
                    suffixBody,
                    ageBody,
                    emailBody,
                    passwordBody,
                    roleBody,
                    bloodTypeBody,
                    phoneBody,
                    locationBody,
                    idPart,
                    selfiePart,
                    bloodTestPart
            ).enqueue(new Callback<RegisterResponse>() {
                @Override
                public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Log.d("REGISTER_SUCCESS", "Message: " + response.body().getMessage());

                        Toast.makeText(RegisterActivity.this,
                                response.body().getMessage(),
                                Toast.LENGTH_LONG).show();

                        Intent intent = new Intent(RegisterActivity.this, VerifyOtpActivity.class);
                        intent.putExtra("email", email);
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

                        Log.e("REGISTER_ERROR", "Code: " + response.code() + " Body: " + errorBody);

                        Toast.makeText(RegisterActivity.this,
                                "Register failed: " + response.code() + "\n" + errorBody,
                                Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<RegisterResponse> call, Throwable t) {
                    Log.e("REGISTER_FAILURE", "Error: " + t.getMessage());
                    Toast.makeText(RegisterActivity.this,
                            "Error: " + t.getMessage(),
                            Toast.LENGTH_LONG).show();
                }
            });

        } catch (Exception e) {
            Toast.makeText(this, "File error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private boolean isValidPassword(String password) {
        return password.matches("^(?=.*[A-Z])(?=.*[^A-Za-z0-9]).{8,}$");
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

    private String getFileName(Uri uri) {
        String result = "Selected file";
        Cursor cursor = getContentResolver().query(uri, null, null, null, null);

        if (cursor != null) {
            int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            if (cursor.moveToFirst() && nameIndex >= 0) {
                result = cursor.getString(nameIndex);
            }
            cursor.close();
        }

        return result;
    }

    private void showDonorEligibilityDialog() {
        String rules =
                "Eligibility / Requirements\n\n" +
                        "1. Age: 17–65 years old\n" +
                        "2. Minimum weight: 50 kg (110 lbs)\n" +
                        "3. Generally healthy with no chronic illness\n" +
                        "4. No fever or active infection\n" +
                        "5. Adequate hemoglobin level\n" +
                        "6. No recent major surgery\n" +
                        "7. Not pregnant or breastfeeding\n\n" +

                        "Temporary Deferral / Not Eligible Temporarily\n\n" +
                        "1. Donated blood within the last 3 months\n" +
                        "2. Recent illness, surgery, or tattoo/piercing\n" +
                        "3. Recent travel to high-risk infectious disease areas\n" +
                        "4. Recently took antibiotics, vaccines, or certain medications\n\n" +

                        "Permanent Deferral / Not Eligible\n\n" +
                        "1. HIV positive\n" +
                        "2. Hepatitis B or C positive\n" +
                        "3. Active cancer\n" +
                        "4. Major chronic disease (heart disease, uncontrolled diabetes, etc.)";

        new AlertDialog.Builder(this)
                .setTitle("Donor Eligibility Rules")
                .setMessage(rules)
                .setPositiveButton("Close", null)
                .show();
    }

    private void showTermsDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Terms & Conditions")
                .setMessage(
                        "1. Users must provide accurate information during registration.\n\n" +
                                "2. Uploaded ID, selfie, and blood type test result are required for verification.\n\n" +
                                "3. The system is only for blood donation matching and communication.\n\n" +
                                "4. Admin has the right to approve or reject accounts.\n\n" +
                                "5. Misuse of the system may result in account rejection or restriction."
                )
                .setPositiveButton("Close", null)
                .show();
    }

    private void showPrivacyDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Privacy Policy")
                .setMessage(
                        "1. Personal data such as name, email, phone number, role, blood type, ID image, selfie, and blood type test result are collected for verification and matching purposes.\n\n" +
                                "2. Uploaded information is only used within the Blood Donor Finder system.\n\n" +
                                "3. The admin reviews user documents manually for approval.\n\n" +
                                "4. User data will not be shared outside the system without authorization.\n\n" +
                                "5. By using the app, you consent to the storage and processing of your data for system functionality."
                )
                .setPositiveButton("Close", null)
                .show();
    }
}