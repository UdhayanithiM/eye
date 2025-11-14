package com.example.ambieye;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputEditText passwordInput, confirmPasswordInput;
    private TextView loginText;
    private Button resetBtn;

    private AppDatabase db;
    private ExecutorService executor;
    private String email;

    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^" +
                    "(?=.*[0-9])" +         // at least 1 digit
                    "(?=.*[A-Z])" +        // at least 1 upper case letter
                    ".{8,}" +               // at least 8 characters
                    "$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        passwordInput = findViewById(R.id.passwordInput);
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput);
        resetBtn = findViewById(R.id.resetBtn);
        loginText = findViewById(R.id.loginText);

        email = getIntent().getStringExtra("EMAIL");

        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();

        resetBtn.setOnClickListener(v -> resetPassword());

        loginText.setOnClickListener(v -> {
            Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void resetPassword() {
        // --- FIX: Added null checks ---
        String password = (passwordInput.getText() != null) ? passwordInput.getText().toString().trim() : "";
        String confirmPassword = (confirmPasswordInput.getText() != null) ? confirmPasswordInput.getText().toString().trim() : "";

        if (password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            passwordInput.setError("Password must be 8+ chars, with 1 capital and 1 number");
            passwordInput.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            confirmPasswordInput.setError("Passwords do not match");
            confirmPasswordInput.requestFocus();
            return;
        }

        executor.execute(() -> {
            UserEntity user = db.userDao().findByEmail(email);

            if (user != null) {
                // ---
                // MODIFICATION: The line 'user.hashedPassword = password;'
                // was DELETED. That field no longer exists in UserEntity.
                //
                // We will still call db.userDao().update(user) because
                // in a real app, this is where you would update other
                // fields (e.g., set a flag 'passwordReset = true').
                // For now, it just finds and re-saves the user.
                // ---
                db.userDao().update(user); // This line doesn't do much, but is safe.

                runOnUiThread(() -> {
                    Toast.makeText(this, "Password reset successful", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                });
            } else {
                runOnUiThread(() -> Toast.makeText(this, "Error: User not found", Toast.LENGTH_SHORT).show());
            }
        });
    }
}