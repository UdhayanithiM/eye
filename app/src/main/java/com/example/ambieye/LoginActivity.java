package com.example.ambieye;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView; // <-- FIX 1: Import AutoCompleteTextView
import android.widget.Button;
import android.widget.EditText;
// import android.widget.Spinner; // <-- FIX 2: Remove old Spinner import
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    // --- FIX 3: Change Spinner to AutoCompleteTextView ---
    private AutoCompleteTextView roleSpinner;
    private EditText emailInput, passwordInput;
    private Button loginBtn;
    private TextView forgotPassword, signupText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Add test users if the list is empty
        if (SignUpActivity.users.isEmpty()) {
            // Patient test user
            SignUpActivity.User patientUser = new SignUpActivity.User("Patient User", "patient@test.com", "admin", "Patient");
            SignUpActivity.users.add(patientUser);

            // Doctor test user
            SignUpActivity.User doctorUser = new SignUpActivity.User("Doctor User", "doctor@test.com", "admin", "Doctor");
            doctorUser.doctorId = "12345";
            SignUpActivity.users.add(doctorUser);
        }

        // --- FIX 4: Find the correct component types ---
        // This line is now correct and will not crash
        roleSpinner = findViewById(R.id.roleSpinner);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginBtn = findViewById(R.id.loginBtn);
        forgotPassword = findViewById(R.id.forgotPassword);
        signupText = findViewById(R.id.signupText);

        // --- FIX 5: Set up the adapter for the AutoCompleteTextView ---
        // (Note: Your XML already links the entries with android:entries="@array/user_roles")
        // We just need to set an adapter for the dropdown appearance
        String[] userRoles = getResources().getStringArray(R.array.user_roles);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                userRoles
        );
        roleSpinner.setAdapter(adapter);

        // (Optional: Set the default selection)
        roleSpinner.setText(userRoles[0], false);

        // --- FIX 6: Delete the old, incompatible Spinner setup lines ---
        // ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
        //        R.array.user_roles, R.layout.spinner_item_layout);
        // adapter.setDropDownViewResource(R.layout.spinner_dropdown_item_layout);
        // roleSpinner.setAdapter(adapter);
        // roleSpinner.setPopupBackgroundResource(R.drawable.bg_spinner_popup);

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

        // --- FIX 7: Get text from AutoCompleteTextView, not selected item ---
        String role = roleSpinner.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        for (SignUpActivity.User user : SignUpActivity.users) {
            if (user.email.equalsIgnoreCase(email) && user.password.equals(password) && user.role.equals(role)) {
                if (role.equals("Patient")) {
                    Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                    intent.putExtra("USER", user);
                    startActivity(intent);
                    finish();
                    return;
                } else if (role.equals("Doctor")) {
                    Intent intent = new Intent(LoginActivity.this, DoctorDashboardActivity.class);
                    intent.putExtra("USER", user);
                    startActivity(intent);
                    finish();
                    return;
                }
            }
        }

        Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show();
    }
}