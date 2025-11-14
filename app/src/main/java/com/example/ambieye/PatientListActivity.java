package com.example.ambieye;

import android.content.SharedPreferences; // <-- ADD
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Toast;
import android.view.View; // <-- ADD
import android.widget.ProgressBar; // <-- ADD

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;

// --- ADD API AND DB IMPORTS ---
import com.example.ambieye.api.ApiService;
import com.example.ambieye.api.RetrofitClient;
import com.example.ambieye.api.model.PatientInfoResponse;
import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
// --- END IMPORTS ---

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call; // <-- ADD
import retrofit2.Callback; // <-- ADD
import retrofit2.Response; // <-- ADD

public class PatientListActivity extends AppCompatActivity {

    private PatientListAdapter adapter;
    private AppDatabase db;
    private ExecutorService executor;
    private ApiService apiService;
    private int doctorLocalId;
    private RecyclerView patientRecyclerView;
    private ProgressBar progressBar; // <-- Enabled this

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_list);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // --- Initialize DB, Executor, and API ---
        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();
        apiService = RetrofitClient.getApiService();
        // TODO: Ensure your XML has a <ProgressBar android:id="@+id/progressBar" ... />
        progressBar = findViewById(R.id.progressBar);

        // --- Get the Doctor's LOCAL ID from the intent ---
        doctorLocalId = getIntent().getIntExtra("LOCAL_USER_ID", -1);
        if (doctorLocalId == -1) {
            Toast.makeText(this, "Error: Doctor ID not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // --- Setup RecyclerView ---
        patientRecyclerView = findViewById(R.id.patientRecyclerView);
        patientRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize adapter with an empty list
        adapter = new PatientListAdapter(this, new ArrayList<>());
        patientRecyclerView.setAdapter(adapter);

        // --- Load the patient list from the SERVER ---
        loadPatientsFromServer();

        // --- Setup Search ---
        TextInputEditText patientSearchInput = findViewById(R.id.patientSearchInput);
        patientSearchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (adapter != null) {
                    adapter.getFilter().filter(s.toString());
                }
            }
            @Override
            public void afterTextChanged(Editable s) { }
        });
    }

    private void loadPatientsFromServer() {
        showLoading(true); // <-- Enabled
        String authToken = getAuthToken();
        if (authToken == null) {
            Toast.makeText(this, "Error: Not Logged In", Toast.LENGTH_SHORT).show();
            showLoading(false); // <-- Enabled
            return;
        }

        apiService.getMyPatients(authToken).enqueue(new Callback<List<PatientInfoResponse>>() {
            @Override
            public void onResponse(Call<List<PatientInfoResponse>> call, Response<List<PatientInfoResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // --- SYNC API DATA TO LOCAL DB ---
                    syncPatientsToDb(response.body());
                } else {
                    Toast.makeText(PatientListActivity.this, "Failed to load patients", Toast.LENGTH_SHORT).show();
                    showLoading(false); // <-- Enabled
                }
            }

            @Override
            public void onFailure(Call<List<PatientInfoResponse>> call, Throwable t) {
                Toast.makeText(PatientListActivity.this, "Network Error. Loading from cache.", Toast.LENGTH_SHORT).show();
                // If network fails, just load whatever is in the local DB
                loadPatientListFromDb();
                // showLoading(false); // loadPatientListFromDb handles this
            }
        });
    }

    private void syncPatientsToDb(List<PatientInfoResponse> patientListFromServer) {
        executor.execute(() -> {
            for (PatientInfoResponse patientInfo : patientListFromServer) {
                // Find patient by email to avoid duplicates
                UserEntity localPatient = db.userDao().findByEmail(patientInfo.getEmail());

                if (localPatient == null) {
                    localPatient = new UserEntity();

                    // --- FIX ---
                    // This entire block is now deleted.
                    // Your new `UserEntity.java` initializes all fields
                    // to `""` by default, making this code unnecessary.
                    // The line `localPatient.hashedPassword = "";` was
                    // the one causing your crash.
                }

                // Update local user with server data
                localPatient.serverId = patientInfo.getId();
                localPatient.email = patientInfo.getEmail();
                localPatient.fullName = patientInfo.getFullName();
                localPatient.role = "Patient"; // We know this
                localPatient.isSynced = true;
                localPatient.linkedDoctorId = doctorLocalId; // Link to this doctor

                if (patientInfo.getAge() != null) {
                    localPatient.age = String.valueOf(patientInfo.getAge());
                }
                if (patientInfo.getGender() != null) {
                    localPatient.gender = patientInfo.getGender();
                }

                // Insert or Replace the user in the database
                db.userDao().insert(localPatient);
            }

            // After sync is complete, load the fresh data from the DB
            loadPatientListFromDb();
        });
    }

    private void loadPatientListFromDb() {
        executor.execute(() -> {
            // Get all patients linked to this doctor from the local DB
            List<UserEntity> patientsFromDb = db.userDao().getPatientsForDoctor(doctorLocalId);

            runOnUiThread(() -> {
                // Update the adapter with the fresh list
                adapter.updateData(patientsFromDb);
                showLoading(false); // <-- Enabled
            });
        });
    }

    // --- Enabled your loading logic ---
    private void showLoading(boolean isLoading) {
        if (progressBar != null) {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        }
        patientRecyclerView.setVisibility(isLoading ? View.GONE : View.VISIBLE);
    }

    private String getAuthToken() {
        SharedPreferences prefs = getSharedPreferences("EyeNovaPrefs", MODE_PRIVATE);
        return prefs.getString("AUTH_TOKEN", null);
    }
}