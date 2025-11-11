package com.example.ambieye;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ambieye.api.ApiService;
import com.example.ambieye.api.RetrofitClient;
import com.example.ambieye.api.model.QueryResponse;
import com.example.ambieye.db.AppDatabase; // <-- ADD THIS IMPORT
import com.example.ambieye.db.UserEntity; // <-- ADD THIS IMPORT
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService; // <-- ADD THIS IMPORT
import java.util.concurrent.Executors; // <-- ADD THIS IMPORT

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// This is the new, separate activity for Doctors
public class DoctorQueriesActivity extends AppCompatActivity {

    private RecyclerView queriesRecyclerView;
    private QueryListAdapter adapter;
    private List<QueryResponse> allQueries = new ArrayList<>();
    private ApiService apiService;
    private TabLayout tabLayout;

    // --- ADDED THESE FIELDS ---
    private AppDatabase db;
    private ExecutorService executor;
    private UserEntity currentUser;
    private int localUserId;
    // --- END ---

    // private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_queries); // Use the new layout

        // --- GET THE LOCAL_USER_ID ---
        // We need this to know who is opening the chat
        localUserId = getIntent().getIntExtra("LOCAL_USER_ID", -1);
        if (localUserId == -1) {
            Toast.makeText(this, "Error: User ID not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        // --- END ---

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Patient Queries"); // New title
        }

        queriesRecyclerView = findViewById(R.id.queriesRecyclerView);
        tabLayout = findViewById(R.id.tabLayout);
        apiService = RetrofitClient.getApiService();

        // --- INITIALIZE DB ---
        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();
        // --- END ---

        setupRecyclerView();
        loadCurrentUserAndQueries(); // Renamed this method
        setupTabs();
    }

    // Handle the back button on the toolbar
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupRecyclerView() {
        queriesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        // We set the adapter after we load the user
    }

    private void setupTabs() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                filterQueries(tab.getPosition());
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }
            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });
    }

    // --- NEW METHOD ---
    // We must get the user from the DB first, so we know their ID and Role
    private void loadCurrentUserAndQueries() {
        executor.execute(() -> {
            currentUser = db.userDao().findById(localUserId);

            // Now that we have the user, initialize the adapter and load queries
            runOnUiThread(() -> {
                if (currentUser == null) {
                    Toast.makeText(this, "Error: Current user not found in local DB", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                // --- THIS IS THE FIX ---
                // Initialize the adapter with the user's ID and Role
                adapter = new QueryListAdapter(this, new ArrayList<>(), currentUser.id, currentUser.role);
                queriesRecyclerView.setAdapter(adapter);
                // --- END OF FIX ---

                // Now load the queries from the network
                loadQueries();
            });
        });
    }


    private void loadQueries() {
        // showLoading(true);
        String authToken = getAuthToken();
        if (authToken == null) {
            Toast.makeText(this, "Error: You are not logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        apiService.getMyQueries(authToken).enqueue(new Callback<List<QueryResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<QueryResponse>> call, @NonNull Response<List<QueryResponse>> response) {
                // showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    allQueries.clear();
                    allQueries.addAll(response.body());
                    filterQueries(tabLayout.getSelectedTabPosition());
                } else {
                    Toast.makeText(DoctorQueriesActivity.this, "Failed to load queries.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<QueryResponse>> call, @NonNull Throwable t) {
                // showLoading(false);
                Toast.makeText(DoctorQueriesActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterQueries(int tabPosition) {
        if (adapter == null) {
            return; // Adapter not ready yet
        }

        List<QueryResponse> filteredList = new ArrayList<>();
        switch (tabPosition) {
            case 1: // Pending
                for (QueryResponse query : allQueries) {
                    if ("Pending".equalsIgnoreCase(query.getStatus())) {
                        filteredList.add(query);
                    }
                }
                break;
            case 2: // Answered
                for (QueryResponse query : allQueries) {
                    if ("Answered".equalsIgnoreCase(query.getStatus())) {
                        filteredList.add(query);
                    }
                }
                break;
            default: // All
                filteredList.addAll(allQueries);
                break;
        }

        // --- THIS IS THE FIX ---
        // Create a new adapter instance with the new list and pass it to the RecyclerView
        adapter = new QueryListAdapter(this, filteredList, currentUser.id, currentUser.role);
        queriesRecyclerView.setAdapter(adapter);
        // --- END OF FIX ---
    }

    private String getAuthToken() {
        SharedPreferences prefs = getSharedPreferences("EyeNovaPrefs", MODE_PRIVATE);
        return prefs.getString("AUTH_TOKEN", null);
    }
}