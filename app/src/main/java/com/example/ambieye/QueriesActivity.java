package com.example.ambieye;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ambieye.api.ApiService;
import com.example.ambieye.api.RetrofitClient;
import com.example.ambieye.api.model.QueryCreateRequest;
import com.example.ambieye.api.model.QueryResponse;
import com.example.ambieye.db.AppDatabase; // <-- IMPORT
import com.example.ambieye.db.UserEntity; // <-- IMPORT
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService; // <-- IMPORT
import java.util.concurrent.Executors; // <-- IMPORT

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QueriesActivity extends AppCompatActivity {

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
        setContentView(R.layout.activity_queries);

        // --- THIS IS THE FIX ---
        // Get the LOCAL_USER_ID from DashboardActivity
        localUserId = getIntent().getIntExtra("LOCAL_USER_ID", -1);
        if (localUserId == -1) {
            Toast.makeText(this, "Error: User ID not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        // --- END OF FIX ---

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Queries");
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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_queries, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_add_query) {
            showCreateQueryDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showCreateQueryDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_create_query, null);
        builder.setView(dialogView);

        EditText etSubject = dialogView.findViewById(R.id.etSubject);
        AutoCompleteTextView spinnerUrgency = dialogView.findViewById(R.id.spinnerUrgency);
        EditText etMessage = dialogView.findViewById(R.id.etMessage);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnSubmit = dialogView.findViewById(R.id.btnSubmit);

        String[] urgencyLevels = getResources().getStringArray(R.array.urgency_levels);
        ArrayAdapter<String> urgencyAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                urgencyLevels
        );
        spinnerUrgency.setAdapter(urgencyAdapter);

        final AlertDialog dialog = builder.create();

        btnSubmit.setOnClickListener(v -> {
            String subject = etSubject.getText().toString().trim();
            String urgency = spinnerUrgency.getText().toString().trim();
            String message = etMessage.getText().toString().trim();

            if (subject.isEmpty() || urgency.isEmpty() || message.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            urgency = urgency.substring(0, 1).toUpperCase() + urgency.substring(1).toLowerCase();
            QueryCreateRequest request = new QueryCreateRequest(subject, urgency, message);
            sendNewQuery(request, dialog);
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void sendNewQuery(QueryCreateRequest request, AlertDialog dialog) {
        String authToken = getAuthToken();
        if (authToken == null) { return; }

        apiService.createQuery(authToken, request).enqueue(new Callback<QueryResponse>() {
            @Override
            public void onResponse(@NonNull Call<QueryResponse> call, @NonNull Response<QueryResponse> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(QueriesActivity.this, "Query submitted!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadQueries(); // Just call loadQueries
                } else {
                    Toast.makeText(QueriesActivity.this, "Error: Could not submit query.", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<QueryResponse> call, @NonNull Throwable t) {
                Toast.makeText(QueriesActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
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
        String authToken = getAuthToken();
        if (authToken == null) {
            Toast.makeText(this, "Error: You are not logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        apiService.getMyQueries(authToken).enqueue(new Callback<List<QueryResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<QueryResponse>> call, @NonNull Response<List<QueryResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allQueries.clear();
                    allQueries.addAll(response.body());
                    filterQueries(tabLayout.getSelectedTabPosition()); // Refresh list
                } else {
                    Toast.makeText(QueriesActivity.this, "Failed to load queries.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<QueryResponse>> call, @NonNull Throwable t) {
                Toast.makeText(QueriesActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterQueries(int tabPosition) {
        if (adapter == null || currentUser == null) { // Added null check for currentUser
            return; // Adapter or user not ready yet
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