// In file: DoctorDashboardActivity.java
package com.example.ambieye;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ambieye.api.ApiService;
import com.example.ambieye.api.RetrofitClient;
import com.example.ambieye.api.model.PatientInfoResponse;
import com.example.ambieye.api.model.QueryResponse;
import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DoctorDashboardActivity extends AppCompatActivity {

    private List<QueryResponse> queryList = new ArrayList<>();

    private UserEntity currentUser;
    private int localUserId;
    private AppDatabase db;
    private ExecutorService executor;

    // --- UI Components ---
    private TextView doctorName, patientsCount, queriesCount;
    private RecyclerView recentPatientsRecyclerView, recentQueriesRecyclerView;
    private LinearLayout noPatientsLayout;

    // --- Adapter variables ---
    private RecentPatientAdapter recentPatientAdapter;
    private QueryListAdapter recentQueriesAdapter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_dashboard);

        localUserId = getIntent().getIntExtra("LOCAL_USER_ID", -1);
        if (localUserId == -1) {
            Toast.makeText(this, "Error: User not found.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();

        doctorName = findViewById(R.id.doctorName);
        patientsCount = findViewById(R.id.patientsCount);
        queriesCount = findViewById(R.id.queriesCount);
        noPatientsLayout = findViewById(R.id.noPatientsLayout);
        CardView patientsCard = findViewById(R.id.patientsCard);
        CardView queriesCard = findViewById(R.id.queriesCard);
        TextView seeAllPatients = findViewById(R.id.seeAllPatients);
        TextView seeAllQueries = findViewById(R.id.seeAllQueries);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        recentPatientsRecyclerView = findViewById(R.id.recentPatientsRecyclerView);
        recentPatientsRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        recentQueriesRecyclerView = findViewById(R.id.recentQueriesRecyclerView);
        recentQueriesRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        if (patientsCard != null) animateCard(patientsCard, 0);
        if (queriesCard != null) animateCard(queriesCard, 100);

        patientsCard.setOnClickListener(v -> openPatientList());
        seeAllPatients.setOnClickListener(v -> openPatientList());

        queriesCard.setOnClickListener(v -> openQueryList());
        seeAllQueries.setOnClickListener(v -> openQueryList());

        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) {
                return true;
            } else if (itemId == R.id.navigation_patients) {
                openPatientList();
                return true;
            } else if (itemId == R.id.navigation_queries) {
                openQueryList(); // This calls the correct method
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
        loadDashboardData();
    }

    private String getAuthToken() {
        SharedPreferences prefs = getSharedPreferences("EyeNovaPrefs", MODE_PRIVATE);
        return prefs.getString("AUTH_TOKEN", null);
    }

    private void loadDashboardData() {
        ApiService apiService = RetrofitClient.getApiService();
        String authToken = getAuthToken();
        if (authToken == null) {
            Toast.makeText(this, "Error: Not logged in.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // --- 1. Load Doctor's Info from Local DB ---
        executor.execute(() -> {
            currentUser = db.userDao().findById(localUserId);
            runOnUiThread(() -> {
                if (currentUser != null) {
                    doctorName.setText("Dr. " + currentUser.fullName);
                }
            });
        });

        // --- 2. Load Patient List FROM THE NETWORK ---
        apiService.getMyPatients(authToken).enqueue(new Callback<List<PatientInfoResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<PatientInfoResponse>> call, @NonNull Response<List<PatientInfoResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<PatientInfoResponse> patientList = response.body();

                    // --- THIS IS NOW FIXED ---
                    // The adapter now accepts List<PatientInfoResponse>
                    // We can now use the correct adapter
                    if (currentUser != null) {
                        recentPatientAdapter = new RecentPatientAdapter(DoctorDashboardActivity.this, patientList, currentUser.email);
                        recentPatientsRecyclerView.setAdapter(recentPatientAdapter);
                    }
                    // --- END OF FIX ---

                    // The count is also set
                    patientsCount.setText(String.valueOf(patientList.size()));

                    if (patientList.isEmpty()) {
                        recentPatientsRecyclerView.setVisibility(View.GONE);
                        noPatientsLayout.setVisibility(View.VISIBLE);
                    } else {
                        recentPatientsRecyclerView.setVisibility(View.VISIBLE);
                        noPatientsLayout.setVisibility(View.GONE);
                    }
                } else {
                    Log.e("DoctorDashboard", "API Error (Patients): " + response.message());
                    Toast.makeText(DoctorDashboardActivity.this, "Could not load patients.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<PatientInfoResponse>> call, @NonNull Throwable t) {
                Log.e("DoctorDashboard", "Network Failure (Patients): " + t.getMessage());
                Toast.makeText(DoctorDashboardActivity.this, "Network error. Check connection.", Toast.LENGTH_SHORT).show();
            }
        });


        // --- 3. Load Query List FROM THE NETWORK ---
        apiService.getMyQueries(authToken).enqueue(new Callback<List<QueryResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<QueryResponse>> call, @NonNull Response<List<QueryResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // We just need the count for the dashboard
                    int queryCount = response.body().size();
                    queriesCount.setText(String.valueOf(queryCount));

                    // We don't need to show the list here, so we leave the adapter parts empty.
                    // The `DoctorQueriesActivity` will show the full list.
                    queryList.clear();
                    if(recentQueriesAdapter == null) {
                        if(currentUser != null) {
                            recentQueriesAdapter = new QueryListAdapter(DoctorDashboardActivity.this, queryList, currentUser.id, currentUser.role);
                            recentQueriesRecyclerView.setAdapter(recentQueriesAdapter);
                        }
                    } else {
                        // --- THIS IS THE FIX FOR THE TYPO ---
                        // just update
                        recentQueriesAdapter = new QueryListAdapter(DoctorDashboardActivity.this, queryList, currentUser.id, currentUser.role);
                        recentQueriesRecyclerView.setAdapter(recentQueriesAdapter);
                        // --- END OF FIX ---
                    }
                } else {
                    Log.e("DoctorDashboard", "API Error (Queries): " + response.message());
                    queriesCount.setText("0");
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<QueryResponse>> call, @NonNull Throwable t) {
                Log.e("DoctorDashboard", "Network Failure (Queries): " + t.getMessage());
                queriesCount.setText("0");
            }
        });
    }

    private void openPatientList() {
        Intent intent = new Intent(DoctorDashboardActivity.this, PatientListActivity.class);
        intent.putExtra("LOCAL_USER_ID", localUserId);
        startActivity(intent);
    }

    // --- THIS METHOD IS CORRECT ---
    private void openQueryList() {
        // This opens the DOCTOR'S query list, not the patient's
        Intent intent = new Intent(DoctorDashboardActivity.this, DoctorQueriesActivity.class);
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