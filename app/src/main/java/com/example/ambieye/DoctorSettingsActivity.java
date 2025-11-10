// In file: DoctorSettingsActivity.java
package com.example.ambieye;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

// --- ADD DATABASE IMPORTS ---
import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
// --- END IMPORTS ---


public class DoctorSettingsActivity extends AppCompatActivity {

    // --- REMOVED old currentUser variable ---
    private TextView userName, userEmail, doctorCodeText;

    // --- ADD DB AND EXECUTOR ---
    private AppDatabase db;
    private ExecutorService executor;
    private int localUserId; // Variable to store the user's ID

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_settings);

        // --- GET LOCAL_USER_ID from Intent ---
        // This ID is passed from DoctorDashboardActivity
        localUserId = getIntent().getIntExtra("LOCAL_USER_ID", -1);
        if (localUserId == -1) {
            // This is a safety check in case the ID was not passed
            Toast.makeText(this, "Error: User ID not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // --- INITIALIZE DB AND EXECUTOR ---
        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();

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

        // --- LOAD USER DATA FROM DATABASE ---
        loadDoctorInfo();

        // Set click listeners
        logoutBtn.setOnClickListener(v -> {
            // Clear the auth token when logging out
            clearAuthToken();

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

    private void loadDoctorInfo() {
        // Run database query on a background thread
        executor.execute(() -> {
            UserEntity doctor = db.userDao().findById(localUserId);

            // Switch back to the UI thread to update the views
            runOnUiThread(() -> {
                if (doctor != null) {
                    userName.setText("Dr. " + doctor.fullName);
                    userEmail.setText(doctor.email);

                    // --- THIS IS THE FIX ---
                    // Display the Doctor's Code from the local database
                    if (doctor.doctor_id_code != null && !doctor.doctor_id_code.isEmpty()) {
                        doctorCodeText.setText(doctor.doctor_id_code);
                    } else {
                        // This might happen if login failed to save the code
                        doctorCodeText.setText("N/A");
                    }
                } else {
                    // This shouldn't happen if login was successful
                    Toast.makeText(this, "Could not load doctor details", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void clearAuthToken() {
        // Clear the stored auth token from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("EyeNovaPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove("AUTH_TOKEN");
        editor.apply();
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