package com.example.ambieye;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ambieye.api.ApiService;
import com.example.ambieye.api.RetrofitClient;
import com.example.ambieye.api.model.LoginRequest;
import com.example.ambieye.api.model.LoginResponse;
import com.example.ambieye.api.model.UserResponse;
import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private AutoCompleteTextView roleSpinner;
    private TextInputEditText emailInput, passwordInput;
    private Button loginBtn;
    private TextView forgotPassword, signupText;

    private AppDatabase db;
    private ExecutorService executor;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();
        apiService = RetrofitClient.getApiService();

        roleSpinner = findViewById(R.id.roleSpinner);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginBtn = findViewById(R.id.loginBtn);
        forgotPassword = findViewById(R.id.forgotPassword);
        signupText = findViewById(R.id.signupText);

        String[] userRoles = getResources().getStringArray(R.array.user_roles);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                userRoles
        );
        roleSpinner.setAdapter(adapter);

        loginBtn.setOnClickListener(v -> loginUser());

        signupText.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
            startActivity(intent);
        });

        forgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
    }

    private void loginUser() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        LoginRequest loginRequest = new LoginRequest(email, password);

        // ATTEMPT ONLINE LOGIN
        apiService.loginUser(loginRequest).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String token = response.body().getAccessToken();
                    fetchProfileAndLogin(token); // Pass token

                } else {
                    runOnUiThread(() ->
                            Toast.makeText(LoginActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show()
                    );
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Network error. Please check your connection.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchProfileAndLogin(String token) {
        String authToken = "Bearer " + token;
        saveAuthToken(authToken);

        apiService.getMyProfile(authToken).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserResponse userResponse = response.body();

                    executor.execute(() -> {
                        UserEntity localUser = db.userDao().findByEmail(userResponse.getEmail());

                        // If user doesn't exist locally, create a new one.
                        if (localUser == null) {
                            localUser = new UserEntity();
                            // All fields are already initialized to ""
                            // in UserEntity.java, so no need to set them here.
                        }

                        // --- MODIFICATION: Update ALL fields from server ---

                        // Basic info
                        localUser.serverId = userResponse.getId();
                        localUser.email = userResponse.getEmail();
                        localUser.fullName = userResponse.getFullName();
                        localUser.role = userResponse.getRole();
                        localUser.doctor_id_code = userResponse.getDoctorIdCode() != null ? userResponse.getDoctorIdCode() : "";
                        localUser.linkedDoctorId = userResponse.getLinkedDoctorId();
                        localUser.isSynced = true;

                        // Personal Details
                        if (userResponse.getAge() != null) {
                            localUser.age = String.valueOf(userResponse.getAge());
                        }
                        if (userResponse.getGender() != null) {
                            localUser.gender = userResponse.getGender();
                        }
                        if (userResponse.getDob() != null) {
                            localUser.dob = userResponse.getDob();
                        }
                        if (userResponse.getFatherName() != null) {
                            localUser.fatherName = userResponse.getFatherName();
                        }
                        if (userResponse.getMotherName() != null) {
                            localUser.motherName = userResponse.getMotherName();
                        }
                        if (userResponse.getAddress() != null) {
                            localUser.address = userResponse.getAddress();
                        }

                        // Security Details
                        if (userResponse.getSecurityQuestion1() != null) {
                            localUser.securityQuestion1 = userResponse.getSecurityQuestion1();
                        }
                        if (userResponse.getSecurityAnswer1() != null) {
                            localUser.securityAnswer1 = userResponse.getSecurityAnswer1();
                        }
                        if (userResponse.getSecurityQuestion2() != null) {
                            localUser.securityQuestion2 = userResponse.getSecurityQuestion2();
                        }
                        if (userResponse.getSecurityAnswer2() != null) {
                            localUser.securityAnswer2 = userResponse.getSecurityAnswer2();
                        }
                        // --- END OF MODIFICATION ---

                        db.userDao().insert(localUser);

                        // Now, finally, log in
                        loginSuccess(localUser.role, localUser.id);
                    });

                } else {
                    runOnUiThread(() ->
                            Toast.makeText(LoginActivity.this, "Login successful, but failed to fetch profile.", Toast.LENGTH_SHORT).show()
                    );
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                runOnUiThread(() ->
                        Toast.makeText(LoginActivity.this, "Login successful, but network error fetching profile.", Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    private void loginSuccess(String role, int localUserId) {
        runOnUiThread(() -> {
            Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show();

            if (role == null) {
                Toast.makeText(this, "Error: User role is not set.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (role.equals("Patient")) {
                Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                intent.putExtra("LOCAL_USER_ID", localUserId);
                startActivity(intent);
                finish();
            } else if (role.equals("Doctor")) {
                Intent intent = new Intent(LoginActivity.this, DoctorDashboardActivity.class);
                intent.putExtra("LOCAL_USER_ID", localUserId);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Error: Unknown user role: " + role, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveAuthToken(String tokenWithBearer) {
        SharedPreferences prefs = getSharedPreferences("EyeNovaPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("AUTH_TOKEN", tokenWithBearer);
        editor.apply();
    }
}