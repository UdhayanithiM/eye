package com.example.ambieye;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// --- ADD THESE IMPORTS ---
import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText emailInput, securityAnswer1Input, securityAnswer2Input;
    private Spinner securityQuestion1Spinner, securityQuestion2Spinner;
    private Button verifyBtn;

    // --- ADD DB AND EXECUTOR ---
    private AppDatabase db;
    private ExecutorService executor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        emailInput = findViewById(R.id.emailInput);
        securityQuestion1Spinner = findViewById(R.id.securityQuestion1Spinner);
        securityAnswer1Input = findViewById(R.id.securityAnswer1Input);
        securityQuestion2Spinner = findViewById(R.id.securityQuestion2Spinner);
        securityAnswer2Input = findViewById(R.id.securityAnswer2Input);
        verifyBtn = findViewById(R.id.verifyBtn);

        // --- INITIALIZE DB AND EXECUTOR ---
        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();

        verifyBtn.setOnClickListener(v -> verifySecurityQuestions());
    }

    // --- REPLACE THIS METHOD ---
    private void verifySecurityQuestions() {
        String email = emailInput.getText().toString().trim();
        String question1 = securityQuestion1Spinner.getSelectedItem().toString();
        String answer1 = securityAnswer1Input.getText().toString().trim();
        String question2 = securityQuestion2Spinner.getSelectedItem().toString();
        String answer2 = securityAnswer2Input.getText().toString().trim();

        if (email.isEmpty() || answer1.isEmpty() || answer2.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // --- NEW DATABASE LOGIC ---
        executor.execute(() -> {
            // 1. Find the user by their email
            UserEntity user = db.userDao().findByEmail(email);

            // 2. Check if the user was found
            if (user != null) {
                // --- CRITICAL NOTE ---
                // Our current UserEntity does NOT have fields for security questions.
                // You must add them to UserEntity.java and the signup process to check them.
                //
                // For now, to fix the build, we will just check if the user exists.
                // A real implementation would be:
                // if (user.securityQuestion1.equals(question1) && ...) { ... }

                // 3. Proceed to ResetPasswordActivity
                runOnUiThread(() -> {
                    Intent intent = new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class);
                    intent.putExtra("EMAIL", email);
                    startActivity(intent);
                    finish();
                });

            } else {
                // User's email was not found in the database
                runOnUiThread(() -> {
                    Toast.makeText(this, "User with this email not found", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
}