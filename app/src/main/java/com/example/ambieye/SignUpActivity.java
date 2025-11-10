package com.example.ambieye;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
// import android.widget.Spinner; // Remove this
import android.widget.AutoCompleteTextView; // Import this
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.Serializable;

public class SignUpActivity extends AppCompatActivity {

    private EditText nameInput, emailInput, passwordInput;
    private Button nextBtn; // Removed backBtn
    private TextView loginText;
    private AutoCompleteTextView roleSpinner; // Changed from Spinner

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        nameInput = findViewById(R.id.nameInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginText = findViewById(R.id.loginText);
        roleSpinner = findViewById(R.id.roleSpinner); // This is now an AutoCompleteTextView
        nextBtn = findViewById(R.id.nextBtn);
        // backBtn = findViewById(R.id.backBtn); // This ID doesn't exist in your XML

        // --- FIX for Spinner Cast Error ---
        // Use an adapter for AutoCompleteTextView
        String[] userRoles = getResources().getStringArray(R.array.user_roles);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                userRoles
        );
        roleSpinner.setAdapter(adapter);
        // --- END OF FIX ---

        nextBtn.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();
            String role = roleSpinner.getText().toString(); // Get text from AutoCompleteTextView

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            if (role.isEmpty()) {
                Toast.makeText(this, "Please select a role", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
                return;
            }

            // Pass the raw data to PersonalDetailsActivity
            Intent intent = new Intent(SignUpActivity.this, PersonalDetailsActivity.class);
            intent.putExtra("USER_NAME", name);
            intent.putExtra("USER_EMAIL", email);
            intent.putExtra("USER_PASSWORD", password);
            intent.putExtra("USER_ROLE", role);
            startActivity(intent);
        });

        // Your XML does not have 'backBtn', so this listener is removed.
        // If you have a back button in a toolbar, you should set its listener.
        // backBtn.setOnClickListener(v -> finish());

        loginText.setOnClickListener(v -> {
            Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    // This static class is still here for other broken files.
    public static class User implements Serializable {
        String name, email, password, role, doctorId;
        String age, dob, gender, fatherName, motherName, address;
        String securityQuestion1, securityAnswer1, securityQuestion2, securityAnswer2;

        public User(String name, String email, String password, String role) {
            this.name = name;
            this.email = email;
            this.password = password;
            this.role = role;
        }

        public User(String name, String email, String password, String role, String securityQuestion1, String securityAnswer1, String securityQuestion2, String securityAnswer2, String doctorId) {
            this.name = name;
            this.email = email;
            this.password = password;
            this.role = role;
            this.securityQuestion1 = securityQuestion1;
            this.securityAnswer1 = securityAnswer1;
            this.securityQuestion2 = securityQuestion2;
            this.securityAnswer2 = securityAnswer2;
            this.doctorId = doctorId;
        }
    }
}