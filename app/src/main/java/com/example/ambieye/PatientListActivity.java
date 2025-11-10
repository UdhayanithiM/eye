package com.example.ambieye;

import android.os.Bundle;
import android.text.Editable; // Import this
import android.text.TextWatcher; // Import this
import android.widget.Toast; // Import this

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

// Import the new components you are using
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;

// --- ADD DATABASE IMPORTS ---
import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
// --- END IMPORTS ---

import java.util.ArrayList;
import java.util.List;

public class PatientListActivity extends AppCompatActivity {

    private PatientListAdapter adapter;
    private List<UserEntity> patientList = new ArrayList<>(); // Use UserEntity
    private AppDatabase db;
    private ExecutorService executor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_list);

        // --- Use the Toolbar for navigation ---
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // --- Initialize DB and Executor ---
        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();

        // --- Get the Doctor's ID from the intent ---
        int doctorId = getIntent().getIntExtra("LOCAL_USER_ID", -1);
        if (doctorId == -1) {
            Toast.makeText(this, "Error: Doctor ID not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // --- Setup RecyclerView ---
        RecyclerView patientRecyclerView = findViewById(R.id.patientRecyclerView);
        patientRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // --- Initialize adapter with an empty list ---
        // We will update this list after the database query
        adapter = new PatientListAdapter(this, patientList);
        patientRecyclerView.setAdapter(adapter);

        // --- Load the real patient list from the database ---
        loadPatientList(doctorId);

        // --- Setup Search ---
        TextInputEditText patientSearchInput = findViewById(R.id.patientSearchInput);
        patientSearchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // When text changes, filter the adapter
                if (adapter != null) {
                    adapter.getFilter().filter(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Not needed
            }
        });
    }

    private void loadPatientList(int doctorId) {
        executor.execute(() -> {
            // This method (getPatientsForDoctor) must be added to UserDao.java
            List<UserEntity> patientsFromDb = db.userDao().getPatientsForDoctor(doctorId);

            runOnUiThread(() -> {
                patientList.clear();
                patientList.addAll(patientsFromDb);
                adapter.notifyDataSetChanged();
            });
        });
    }
}