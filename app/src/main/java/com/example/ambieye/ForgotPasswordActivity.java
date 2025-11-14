package com.example.ambieye;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView; // <-- MODIFICATION: Import TextView
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// MODIFICATION: Import the correct TextInputEditText
import com.google.android.material.textfield.TextInputEditText;

import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ForgotPasswordActivity extends AppCompatActivity {

    // MODIFICATION: Use the correct class
    private TextInputEditText emailInput, securityAnswer1Input, securityAnswer2Input;
    private AutoCompleteTextView securityQuestion1Spinner, securityQuestion2Spinner;
    private Button verifyBtn;
    private TextView backToLogin; // <-- MODIFICATION: Added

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
        backToLogin = findViewById(R.id.backToLogin); // <-- MODIFICATION: Find view

        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();

        // Setup the dropdowns
        String[] questions = getResources().getStringArray(R.array.security_questions);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                questions
        );
        securityQuestion1Spinner.setAdapter(adapter);
        securityQuestion2Spinner.setAdapter(adapter);

        verifyBtn.setOnClickListener(v -> verifySecurityQuestions());

        // <-- MODIFICATION: Set click listener
        backToLogin.setOnClickListener(v -> {
            startActivity(new Intent(ForgotPasswordActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void verifySecurityQuestions() {
        String email = emailInput.getText().toString().trim();
        String question1 = securityQuestion1Spinner.getText().toString();
        String answer1 = securityAnswer1Input.getText().toString().trim();
        String question2 = securityQuestion2Spinner.getText().toString();
        String answer2 = securityAnswer2Input.getText().toString().trim();

        if (email.isEmpty() || answer1.isEmpty() || answer2.isEmpty() || question1.isEmpty() || question2.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        executor.execute(() -> {
            UserEntity user = db.userDao().findByEmail(email);

            if (user != null) {
                // Check the saved questions/answers against what the user typed
                boolean q1Matches = user.securityQuestion1 != null && user.securityQuestion1.equals(question1) &&
                        user.securityAnswer1 != null && user.securityAnswer1.equalsIgnoreCase(answer1);

                boolean q2Matches = user.securityQuestion2 != null && user.securityQuestion2.equals(question2) &&
                        user.securityAnswer2 != null && user.securityAnswer2.equalsIgnoreCase(answer2);

                if (q1Matches && q2Matches) {
                    // Success! Proceed to ResetPasswordActivity
                    runOnUiThread(() -> {
                        Intent intent = new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class);
                        intent.putExtra("EMAIL", email);
                        startActivity(intent);
                        finish();
                    });
                } else {
                    // Security questions were wrong
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Security questions or answers are incorrect", Toast.LENGTH_SHORT).show();
                    });
                }

            } else {
                // User's email was not found in the database
                runOnUiThread(() -> {
                    Toast.makeText(this, "User with this email not found", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
}