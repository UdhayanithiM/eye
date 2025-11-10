package com.example.ambieye;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class DoctorSettingsActivity extends AppCompatActivity {

    private SignUpActivity.User currentUser;
    private TextView userName, userEmail, doctorCodeText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Use the new layout file
        setContentView(R.layout.activity_doctor_settings);

        currentUser = (SignUpActivity.User) getIntent().getSerializableExtra("USER");

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Find all views
        userName = findViewById(R.id.userName);
        userEmail = findViewById(R.id.userEmail);
        doctorCodeText = findViewById(R.id.doctorCodeText);
        Button logoutBtn = findViewById(R.id.logoutBtn);
        Button deleteAccountBtn = findViewById(R.id.deleteAccountBtn);

        // Set user info
        if (currentUser != null) {
            userName.setText("Dr. " + currentUser.name);
            userEmail.setText(currentUser.email);

            // This is the key part: Display the Doctor's Code
            if (currentUser.doctorId != null && !currentUser.doctorId.isEmpty()) {
                doctorCodeText.setText(currentUser.doctorId);
            } else {
                // Set a default code if it's missing (like from your test user)
                doctorCodeText.setText("12345"); // Fallback
            }
        }

        // Set click listeners
        logoutBtn.setOnClickListener(v -> {
            Intent intent = new Intent(DoctorSettingsActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        deleteAccountBtn.setOnClickListener(v -> {
            // TODO: Implement account deletion logic
            Toast.makeText(this, "Delete Account Clicked", Toast.LENGTH_SHORT).show();
        });

        // TODO: Add click listeners for Help, About, and Privacy
        // findViewById(R.id.helpSupportBtn).setOnClickListener(v -> ...);
        // findViewById(R.id.aboutBtn).setOnClickListener(v -> ...);
        // findViewById(R.id.privacyBtn).setOnClickListener(v -> ...);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle the toolbar's back button
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}