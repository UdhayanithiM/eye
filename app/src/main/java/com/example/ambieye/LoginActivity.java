package com.example.ambieye;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.example.ambieye.api.ApiService;
import com.example.ambieye.api.RetrofitClient;
import com.example.ambieye.api.model.LoginRequest;
import com.example.ambieye.api.model.LoginResponse;
import android.content.SharedPreferences;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // ADD THIS
        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();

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

        roleSpinner.setText(userRoles[0], false);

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
        String role = roleSpinner.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService apiService = RetrofitClient.getApiService();
        LoginRequest loginRequest = new LoginRequest(email, password);

        apiService.loginUser(loginRequest).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // --- ONLINE LOGIN SUCCESS ---
                    String token = response.body().getAccessToken();

                    // --- THIS IS THE FIX ---
                    // Run token saving on a background thread
                    executor.execute(() -> {
                        saveAuthToken(token);
                    });
                    // --- END OF FIX ---

                    // For now, let's just log in offline to get the ID.
                    loginOffline(email, password, role);

                } else {
                    // --- ONLINE LOGIN FAILED (e.g., wrong password) ---
                    loginOffline(email, password, role);
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                // --- NETWORK FAILED (e.g., no internet, server down) ---
                Toast.makeText(LoginActivity.this, "Offline mode", Toast.LENGTH_SHORT).show();
                loginOffline(email, password, role);
            }
        });
    }

    private void loginOffline(String email, String password, String role) {
        executor.execute(() -> {
            UserEntity user = db.userDao().findByEmail(email);

            if (user != null && user.hashedPassword.equals(password) && user.role.equals(role)) {
                // --- OFFLINE LOGIN SUCCESS ---
                loginSuccess(role, user.id);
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
            }
        });
    }

    private void saveAuthToken(String token) {
        // --- Store the auth token ---
        SharedPreferences prefs = getSharedPreferences("EyeNovaPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("AUTH_TOKEN", "Bearer " + token); // Add "Bearer " prefix
        editor.apply();
    }
}