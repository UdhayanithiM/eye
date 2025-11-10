// In PersonalDetailsActivity.java
package com.example.ambieye;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// --- ADD DATABASE IMPORTS ---
import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// (No more Random import)

public class PersonalDetailsActivity extends AppCompatActivity {

    private EditText ageInput, dobInput, genderInput, fatherNameInput, motherNameInput, addressInput, securityAnswer1Input, securityAnswer2Input;
    private Spinner securityQuestion1Spinner, securityQuestion2Spinner;

    // --- ADD DB AND EXECUTOR ---
    private AppDatabase db;
    private ExecutorService executor;

    // --- Variables to hold data from SignUpActivity ---
    private String userName, userEmail, userPassword, userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_details);

        // --- Get data from SignUpActivity's intent ---
        Intent intent = getIntent();
        userName = intent.getStringExtra("USER_NAME");
        userEmail = intent.getStringExtra("USER_EMAIL");
        userPassword = intent.getStringExtra("USER_PASSWORD");
        userRole = intent.getStringExtra("USER_ROLE");

        // --- Check if data is missing (should not happen) ---
        if (userEmail == null) {
            Toast.makeText(this, "Registration error, please restart.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // --- Initialize UI ---
        ageInput = findViewById(R.id.ageInput);
        dobInput = findViewById(R.id.dobInput);
        genderInput = findViewById(R.id.genderInput);
        fatherNameInput = findViewById(R.id.fatherNameInput);
        motherNameInput = findViewById(R.id.motherNameInput);
        addressInput = findViewById(R.id.addressInput);
        securityQuestion1Spinner = findViewById(R.id.securityQuestion1Spinner);
        securityAnswer1Input = findViewById(R.id.securityAnswer1Input);
        securityQuestion2Spinner = findViewById(R.id.securityQuestion2Spinner);
        securityAnswer2Input = findViewById(R.id.securityAnswer2Input);

        Button backBtn = findViewById(R.id.backBtn);
        Button submitBtn = findViewById(R.id.submitBtn);

        // --- Initialize DB and Executor ---
        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();

        // --- Setup Spinners ---
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.security_questions, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        securityQuestion1Spinner.setAdapter(adapter);
        securityQuestion2Spinner.setAdapter(adapter);

        backBtn.setOnClickListener(v -> finish());

        // --- THIS IS THE NEW SUBMIT LOGIC ---
        submitBtn.setOnClickListener(v -> {
            // Get data from this activity's fields
            String age = ageInput.getText().toString();
            String gender = genderInput.getText().toString();
            // (Note: other fields like dob, fatherName, address are not in our UserEntity)
            String answer1 = securityAnswer1Input.getText().toString().trim();
            String answer2 = securityAnswer2Input.getText().toString().trim();
            String question1 = securityQuestion1Spinner.getSelectedItem().toString();
            String question2 = securityQuestion2Spinner.getSelectedItem().toString();

            if (answer1.isEmpty() || answer2.isEmpty()) {
                Toast.makeText(this, "Please answer both security questions", Toast.LENGTH_SHORT).show();
                return;
            }

            if (question1.equals(question2)) {
                Toast.makeText(this, "Please select two different security questions", Toast.LENGTH_SHORT).show();
                return;
            }

            // --- All validation passed, save to DB on background thread ---
            executor.execute(() -> {
                // 1. Check if user already exists
                UserEntity existingUser = db.userDao().findByEmail(userEmail);
                if (existingUser != null) {
                    runOnUiThread(() ->
                            Toast.makeText(PersonalDetailsActivity.this, "User with this email already exists", Toast.LENGTH_SHORT).show()
                    );
                    return;
                }

                // 2. Create the new UserEntity
                UserEntity newUser = new UserEntity();
                newUser.fullName = userName;
                newUser.email = userEmail;
                newUser.hashedPassword = userPassword; // Will be hashed in Phase 3
                newUser.role = userRole;
                newUser.age = age;
                newUser.gender = gender;
                newUser.isSynced = false;

                // TODO: You must add securityQuestion/Answer fields to UserEntity.java
                // to save them. For example:
                // newUser.securityQuestion1 = question1;
                // newUser.securityAnswer1 = answer1;

                // We no longer generate a doctorId here. That is done by the backend.

                // 3. Insert the new user into the database
                db.userDao().insert(newUser);

                // 4. Go to Login screen
                runOnUiThread(() -> {
                    Toast.makeText(this, "Sign Up Successful!", Toast.LENGTH_SHORT).show();
                    Intent loginIntent = new Intent(PersonalDetailsActivity.this, LoginActivity.class);
                    loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(loginIntent);
                    finish();
                });
            });
        });
    }
}