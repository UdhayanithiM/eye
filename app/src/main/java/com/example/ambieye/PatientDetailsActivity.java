package com.example.ambieye;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

// --- ADD DATABASE IMPORTS ---
import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PatientDetailsActivity extends AppCompatActivity {

    // --- ADD DB AND EXECUTOR ---
    private AppDatabase db;
    private ExecutorService executor;

    // --- Class-level variables for UI and ID ---
    private TextView patientNameValue;
    private TextView patientEmailValue;
    private FloatingActionButton editProfileFab;
    private int localPatientId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_details);

        // --- 1. GET THE LOCAL PATIENT ID ---
        localPatientId = getIntent().getIntExtra("LOCAL_PATIENT_ID", -1);
        if (localPatientId == -1) {
            Toast.makeText(this, "Error: Patient ID not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // --- 2. INITIALIZE DB AND EXECUTOR ---
        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();

        // --- 3. SETUP TOOLBAR ---
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // --- 4. FIND UI COMPONENTS ---
        patientNameValue = findViewById(R.id.patientNameValue);
        patientEmailValue = findViewById(R.id.patientEmailValue);
        editProfileFab = findViewById(R.id.editProfileFab);

        // --- 5. REMOVE OLD, BROKEN CODE ---
        // SignUpActivity.User user = (SignUpActivity.User) getIntent().getSerializableExtra("USER");
        // if (user != null) { ... }
        // editProfileFab.setOnClickListener(v -> { ... });
        // The addDoctorButton logic is also removed as it was commented out.

        // --- 6. LOAD PATIENT DATA FROM DB ---
        loadPatientData();
    }

    private void loadPatientData() {
        executor.execute(() -> {
            // 1. Fetch patient from DB on background thread
            UserEntity patient = db.userDao().findById(localPatientId);

            // 2. Update UI on the main thread
            runOnUiThread(() -> {
                if (patient != null) {
                    patientNameValue.setText(patient.fullName);
                    patientEmailValue.setText(patient.email);

                    // 3. Set the FAB click listener HERE
                    // Now it passes the correct ID to the edit activity
                    editProfileFab.setOnClickListener(v -> {
                        Intent intent = new Intent(PatientDetailsActivity.this, EditProfileActivity.class);
                        // Pass the ID, not the old "USER" object
                        intent.putExtra("LOCAL_USER_ID", localPatientId);
                        startActivity(intent);
                    });

                } else {
                    Toast.makeText(this, "Failed to load patient data.", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}