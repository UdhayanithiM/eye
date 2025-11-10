package com.example.ambieye;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// --- ADD DATABASE IMPORTS ---
import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ResetPasswordActivity extends AppCompatActivity {

    private EditText passwordInput, confirmPasswordInput;

    // --- ADD DB AND EXECUTOR ---
    private AppDatabase db;
    private ExecutorService executor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        passwordInput = findViewById(R.id.passwordInput);
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput);
        Button resetBtn = findViewById(R.id.resetBtn);

        String email = getIntent().getStringExtra("EMAIL");

        // --- INITIALIZE DB AND EXECUTOR ---
        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();

        resetBtn.setOnClickListener(v -> {
            String password = passwordInput.getText().toString().trim();
            String confirmPassword = confirmPasswordInput.getText().toString().trim();

            if (password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            // --- NEW DATABASE LOGIC ---
            executor.execute(() -> {
                // 1. Find the user by email
                UserEntity user = db.userDao().findByEmail(email);

                if (user != null) {
                    // 2. Update the user object's password
                    user.hashedPassword = password; // Set the new password

                    // 3. Save the updated user to the database
                    db.userDao().update(user); // This requires a new method in UserDao

                    // 4. Go back to login on the main thread
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Password reset successful", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    });
                } else {
                    // This should not happen if ForgotPasswordActivity worked, but it's good to check
                    runOnUiThread(() -> Toast.makeText(this, "Error: User not found", Toast.LENGTH_SHORT).show());
                }
            });
            // --- END NEW LOGIC ---
        });
    }
}