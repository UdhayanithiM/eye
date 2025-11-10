// In file: DoctorDashboardActivity.java
package com.example.ambieye;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

// --- NEW/UPDATED IMPORTS ---
import com.example.ambieye.api.model.QueryResponse; // <-- FIX 1: Use QueryResponse
import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DoctorDashboardActivity extends AppCompatActivity {

    // --- FIX 2: Use QueryResponse ---
    private List<QueryResponse> queryList = new ArrayList<>();

    // --- UPDATED USER TYPE AND NEW DB FIELDS ---
    private UserEntity currentUser;
    private int localUserId;
    private AppDatabase db;
    private ExecutorService executor;

    // --- UI Components ---
    private TextView doctorName, patientsCount, queriesCount;
    private RecyclerView recentPatientsRecyclerView, recentQueriesRecyclerView;
    private LinearLayout noPatientsLayout;

    // --- Adapter variables (will be initialized later) ---
    private RecentPatientAdapter recentPatientAdapter;
    private QueryListAdapter recentQueriesAdapter; // <-- FIX 3: Use QueryListAdapter


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_dashboard);

        // --- Get local user ID from LoginActivity ---
        localUserId = getIntent().getIntExtra("LOCAL_USER_ID", -1);
        if (localUserId == -1) {
            // If ID is missing, something is wrong. Go back to login.
            Toast.makeText(this, "Error: User not found.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // --- Initialize Database and Executor ---
        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();

        // --- Initialize UI Components ---
        doctorName = findViewById(R.id.doctorName);
        patientsCount = findViewById(R.id.patientsCount);
        queriesCount = findViewById(R.id.queriesCount);
        noPatientsLayout = findViewById(R.id.noPatientsLayout);
        CardView patientsCard = findViewById(R.id.patientsCard);
        CardView queriesCard = findViewById(R.id.queriesCard);
        TextView seeAllPatients = findViewById(R.id.seeAllPatients);
        TextView seeAllQueries = findViewById(R.id.seeAllQueries);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        // --- Setup RecyclerViews (but don't set adapters yet) ---
        recentPatientsRecyclerView = findViewById(R.id.recentPatientsRecyclerView);
        recentPatientsRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)); // Set to horizontal

        recentQueriesRecyclerView = findViewById(R.id.recentQueriesRecyclerView);
        recentQueriesRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // --- Animate Cards ---
        if (patientsCard != null) animateCard(patientsCard, 0);
        if (queriesCard != null) animateCard(queriesCard, 100);

        // --- Setup Click Listeners ---
        patientsCard.setOnClickListener(v -> openPatientList());
        seeAllPatients.setOnClickListener(v -> openPatientList());
        queriesCard.setOnClickListener(v -> openQueryList());
        seeAllQueries.setOnClickListener(v -> openQueryList());

        // --- Setup Bottom Navigation ---
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) {
                return true;
            } else if (itemId == R.id.navigation_patients) {
                openPatientList();
                return true;
            } else if (itemId == R.id.navigation_queries) {
                openQueryList();
                return true;
            } else if (itemId == R.id.navigation_settings) {
                Intent intent = new Intent(DoctorDashboardActivity.this, DoctorSettingsActivity.class);
                intent.putExtra("LOCAL_USER_ID", localUserId);
                startActivity(intent);
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Load all data from the database on a background thread
        loadDashboardData();
    }

    private void loadDashboardData() {
        executor.execute(() -> {
            // 1. Get the current user
            currentUser = db.userDao().findById(localUserId);

            // 2. Get the patient list (from local DB)
            List<UserEntity> patientList = db.userDao().getPatientsForDoctor(localUserId);

            // 3. Get the query list
            // TODO: This requires a QueryDao and QueryEntity.
            // For now, we will use an empty list.
            queryList.clear();
            // When DAO is updated, this will be:
            // queryList.addAll(db.queryDao().getQueriesForDoctor(localUserId));

            // --- Update the UI on the Main Thread ---
            runOnUiThread(() -> {
                if (currentUser != null) {
                    doctorName.setText("Dr. " + currentUser.fullName);

                    // --- INITIALIZE AND SET ADAPTERS HERE ---
                    // 4. Create and set Patient Adapter
                    // (RecentPatientAdapter is the correct one for the dashboard)
                    recentPatientAdapter = new RecentPatientAdapter(this, patientList, currentUser.email);
                    recentPatientsRecyclerView.setAdapter(recentPatientAdapter);

                    // 5. Create and set Query Adapter
                    // --- FIX 4: Use new QueryListAdapter and its constructor ---
                    recentQueriesAdapter = new QueryListAdapter(this, queryList);
                    recentQueriesRecyclerView.setAdapter(recentQueriesAdapter);

                    // Update patient count and visibility
                    patientsCount.setText(String.valueOf(patientList.size()));
                    if (patientList.isEmpty()) {
                        recentPatientsRecyclerView.setVisibility(View.GONE);
                        noPatientsLayout.setVisibility(View.VISIBLE);
                    } else {
                        recentPatientsRecyclerView.setVisibility(View.VISIBLE);
                        noPatientsLayout.setVisibility(View.GONE);
                    }

                    // Update query count
                    queriesCount.setText(String.valueOf(queryList.size()));
                }
            });
        });
    }

    // --- Helper methods to avoid duplicate code ---
    private void openPatientList() {
        Intent intent = new Intent(DoctorDashboardActivity.this, PatientListActivity.class);
        intent.putExtra("LOCAL_USER_ID", localUserId);
        startActivity(intent);
    }

    private void openQueryList() {
        Intent intent = new Intent(DoctorDashboardActivity.this, QueriesActivity.class);
        intent.putExtra("LOCAL_USER_ID", localUserId);
        startActivity(intent);
    }

    private void animateCard(View view, long startDelay) {
        view.setAlpha(0f);
        view.setTranslationY(50);

        ObjectAnimator alphaAnimator = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f);
        alphaAnimator.setDuration(500);

        ObjectAnimator translationAnimator = ObjectAnimator.ofFloat(view, "translationY", 50, 0);
        translationAnimator.setDuration(500);

        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(alphaAnimator, translationAnimator);
        animatorSet.setStartDelay(startDelay);
        animatorSet.start();
    }
}