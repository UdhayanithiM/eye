// In file: LoginActivity.java
package com.example.ambieye;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast; // <-- THIS IS THE MISSING IMPORT

import androidx.appcompat.app.AppCompatActivity;

// --- NEW/REQUIRED IMPORTS ---
import com.example.ambieye.api.ApiService;
import com.example.ambieye.api.RetrofitClient;
import com.example.ambieye.api.model.LoginRequest;
import com.example.ambieye.api.model.LoginResponse;
import com.example.ambieye.api.model.UserResponse; // <-- IMPORTANT
import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
// --- END IMPORTS ---

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private AutoCompleteTextView roleSpinner;
    private EditText emailInput, passwordInput;
    private Button loginBtn;
    private TextView forgotPassword, signupText;

    private AppDatabase db;
    private ExecutorService executor;
    private ApiService apiService; // <-- Make this a class variable

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();
        // Initialize ApiService here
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
        // We don't need the 'role' from the spinner. The server will tell us the role.

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        LoginRequest loginRequest = new LoginRequest(email, password);

        // 1. ATTEMPT ONLINE LOGIN
        apiService.loginUser(loginRequest).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // --- ONLINE LOGIN SUCCESS (200 OK) ---
                    String token = response.body().getAccessToken();
                    // Now, save token and fetch the user's profile
                    fetchProfileAndLogin(token, password); // Pass password for offline saving

                } else {
                    // --- ONLINE LOGIN FAILED (e.g., 401 Wrong Password) ---
                    runOnUiThread(() ->
                            Toast.makeText(LoginActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show()
                    );
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                // --- NETWORK FAILED (Server is off, no internet) ---
                // NOW we try to login using the local database.
                Toast.makeText(LoginActivity.this, "Network error. Trying offline login...", Toast.LENGTH_SHORT).show();
                loginOffline(email, password);
            }
        });
    }

    private void fetchProfileAndLogin(String token, String password) {
        String authToken = "Bearer " + token;

        // Save the token in SharedPreferences
        saveAuthToken(authToken);

        // Now, get the user's profile from the server
        apiService.getMyProfile(authToken).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserResponse userResponse = response.body();

                    // We have the user! Now save/update them in the local DB
                    executor.execute(() -> {
                        UserEntity localUser = db.userDao().findByEmail(userResponse.getEmail());

                        // --- THIS IS THE FIX ---
                        if (localUser == null) {
                            localUser = new UserEntity(); // User exists on server but not on this device

                            // We MUST initialize non-server fields to prevent null pointer crash
                            localUser.age = "";
                            localUser.gender = "";
                            localUser.securityQuestion1 = "";
                            localUser.securityAnswer1 = "";
                            localUser.securityQuestion2 = "";
                            localUser.securityAnswer2 = "";
                        }
                        // --- END OF FIX ---

                        // Update local user with server data
                        localUser.serverId = userResponse.getId();
                        localUser.email = userResponse.getEmail();
                        localUser.fullName = userResponse.getFullName();
                        localUser.role = userResponse.getRole();
                        localUser.doctor_id_code = userResponse.getDoctorIdCode() != null ? userResponse.getDoctorIdCode() : "";
                        localUser.linkedDoctorId = userResponse.getLinkedDoctorId();
                        localUser.isSynced = true;

                        // Also update age and gender if server provides them
                        if (userResponse.getAge() != null) {
                            localUser.age = String.valueOf(userResponse.getAge());
                        }
                        if (userResponse.getGender() != null) {
                            localUser.gender = userResponse.getGender();
                        }

                        // IMPORTANT: Save the plain-text password for offline login
                        localUser.hashedPassword = password;

                        // This will either INSERT a new user or REPLACE an existing one
                        db.userDao().insert(localUser);

                        // Now, finally, log in
                        loginSuccess(localUser.role, localUser.id);
                    });

                } else {
                    // This is bad, we logged in but couldn't get the profile
                    runOnUiThread(() ->
                            Toast.makeText(LoginActivity.this, "Login successful, but failed to fetch profile.", Toast.LENGTH_SHORT).show()
                    );
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                // This is also bad
                runOnUiThread(() ->
                        Toast.makeText(LoginActivity.this, "Login successful, but network error fetching profile.", Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    private void loginOffline(String email, String password) {
        executor.execute(() -> {
            UserEntity user = db.userDao().findByEmail(email);

            // --- THIS IS THE FIXED OFFLINE CHECK ---
            // We check the password the user typed against the plain-text
            // password we saved in the local database.
            // We also DO NOT check the role from the spinner.
            if (user != null && user.hashedPassword != null && user.hashedPassword.equals(password)) {
                // --- OFFLINE LOGIN SUCCESS ---
                // We trust the role saved in our local database
                loginSuccess(user.role, user.id);
            } else {
                // --- LOGIN FAILED (both online and offline) ---
                runOnUiThread(() ->
                        Toast.makeText(LoginActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    private void loginSuccess(String role, int localUserId) {
        // Helper method to navigate after any successful login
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
                // Failsafe in case role is null or invalid
                Toast.makeText(this, "Error: Unknown user role: " + role, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveAuthToken(String tokenWithBearer) {
        // Store the auth token (it already has "Bearer ")
        SharedPreferences prefs = getSharedPreferences("EyeNovaPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("AUTH_TOKEN", tokenWithBearer);
        editor.apply();
    }
}