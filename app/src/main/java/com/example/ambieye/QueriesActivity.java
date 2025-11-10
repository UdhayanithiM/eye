package com.example.ambieye;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar; // <-- ADD
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager; // <-- ADD
import androidx.recyclerview.widget.RecyclerView; // <-- ADD

// --- ADD API AND MODEL IMPORTS ---
import com.example.ambieye.api.ApiService;
import com.example.ambieye.api.RetrofitClient;
import com.example.ambieye.api.model.QueryResponse;
import com.google.android.material.tabs.TabLayout; // <-- ADD

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
// --- END IMPORTS ---

public class QueriesActivity extends AppCompatActivity {

    private RecyclerView queriesRecyclerView;
    private QueryListAdapter adapter; // Use our new adapter
    private List<QueryResponse> allQueries = new ArrayList<>();
    private ApiService apiService;
    private TabLayout tabLayout;

    // TODO: You might need a ProgressBar in your activity_queries.xml
    // private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_queries);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Queries");
        }

        // --- INITIALIZE VIEWS AND API ---
        queriesRecyclerView = findViewById(R.id.queriesRecyclerView);
        tabLayout = findViewById(R.id.tabLayout);
        // progressBar = findViewById(R.id.progressBar); // Find your progress bar

        apiService = RetrofitClient.getApiService();

        setupRecyclerView();
        loadQueries();
        setupTabs();
    }

    private void setupRecyclerView() {
        queriesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        // Initialize adapter with an empty list
        adapter = new QueryListAdapter(this, new ArrayList<>());
        queriesRecyclerView.setAdapter(adapter);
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

    private void loadQueries() {
        // showLoading(true);
        String authToken = getAuthToken();
        if (authToken == null) {
            Toast.makeText(this, "Error: You are not logged in.", Toast.LENGTH_SHORT).show();
            // showLoading(false);
            return;
        }

        apiService.getMyQueries(authToken).enqueue(new Callback<List<QueryResponse>>() {
            @Override
            public void onResponse(Call<List<QueryResponse>> call, Response<List<QueryResponse>> response) {
                // showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    allQueries.clear();
                    allQueries.addAll(response.body());
                    // By default, show all queries (tab 0)
                    filterQueries(tabLayout.getSelectedTabPosition());
                } else {
                    Toast.makeText(QueriesActivity.this, "Failed to load queries.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<QueryResponse>> call, Throwable t) {
                // showLoading(false);
                Toast.makeText(QueriesActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterQueries(int tabPosition) {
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

        // Update the adapter with the new filtered list
        adapter = new QueryListAdapter(this, filteredList);
        queriesRecyclerView.setAdapter(adapter);
    }

    // private void showLoading(boolean isLoading) {
    //     if (progressBar != null) {
    //         progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    //     }
    //     queriesRecyclerView.setVisibility(isLoading ? View.GONE : View.VISIBLE);
    // }

    private String getAuthToken() {
        SharedPreferences prefs = getSharedPreferences("EyeNovaPrefs", MODE_PRIVATE);
        return prefs.getString("AUTH_TOKEN", null);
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