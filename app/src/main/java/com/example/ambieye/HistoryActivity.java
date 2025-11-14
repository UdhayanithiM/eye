package com.example.ambieye;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log; // <-- 1. ADD THIS IMPORT
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ambieye.api.ApiService;
import com.example.ambieye.api.RetrofitClient;
import com.example.ambieye.api.model.GameSessionResponse;

import java.text.ParseException; // <-- 2. ADD THIS IMPORT
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView historyRecyclerView;
    private HistoryAdapter adapter;
    private List<HistoryItem> historyItemList;
    private ApiService apiService;
    private int localUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        localUserId = getIntent().getIntExtra("LOCAL_USER_ID", -1);
        if (localUserId == -1) {
            Toast.makeText(this, "Error: User ID not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        apiService = RetrofitClient.getApiService();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.history_title);
        }

        historyRecyclerView = findViewById(R.id.historyRecyclerView);
        historyRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        historyItemList = new ArrayList<>();
        adapter = new HistoryAdapter(historyItemList);
        historyRecyclerView.setAdapter(adapter);

        loadHistoryData();
    }

    private String getAuthToken() {
        SharedPreferences prefs = getSharedPreferences("EyeNovaPrefs", MODE_PRIVATE);
        return prefs.getString("AUTH_TOKEN", null);
    }

    private void loadHistoryData() {
        String authToken = getAuthToken();
        if (authToken == null) {
            Toast.makeText(this, "You are not logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        apiService.getMyGameSessions(authToken).enqueue(new Callback<List<GameSessionResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<GameSessionResponse>> call, @NonNull Response<List<GameSessionResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<GameSessionResponse> sessions = response.body();
                    // This call is now successful because Gson can parse the String date
                    processSessions(sessions);
                } else {
                    Toast.makeText(HistoryActivity.this, "Failed to load history.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<GameSessionResponse>> call, @NonNull Throwable t) {
                // This block will no longer be hit by the date parsing error
                Toast.makeText(HistoryActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * This method is now FIXED to handle the String date format.
     */
    private void processSessions(List<GameSessionResponse> sessions) {
        List<HistoryItem> newList = new ArrayList<>();

        // --- FIX: Define an INPUT parser for the server's date string ---
        // This format ("yyyy-MM-dd'T'HH:mm:ss") matches your server log: "2025-11-11T11:15:09"
        SimpleDateFormat inputParser = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
        // --- END FIX ---

        // Date formatters for the UI (these are correct)
        SimpleDateFormat dayFormat = new SimpleDateFormat("d", Locale.getDefault());
        SimpleDateFormat monthFormat = new SimpleDateFormat("EEE, MMM", Locale.getDefault());

        for (GameSessionResponse session : sessions) {
            Date date; // This will hold the parsed date
            try {
                // --- FIX: Get the String from the response and parse it ---
                // Note: If your server date includes microseconds (e.g., .123456)
                // you must change the inputParser format string to:
                // "yyyy-MM-dd'T'HH:mm:ss.SSSSSS"
                date = inputParser.parse(session.getDatePlayed());
                // --- END FIX ---

            } catch (ParseException e) {
                Log.e("HistoryActivity", "Failed to parse date: " + session.getDatePlayed(), e);
                // Fallback to the current time if parsing fails
                date = new Date();
            }

            // Now the rest of your original code works perfectly
            String dayNum = dayFormat.format(date);
            String dayMonth = monthFormat.format(date);
            String time = String.format(Locale.getDefault(), "%.1f min", session.getDurationSeconds() / 60.0f);

            newList.add(new HistoryItem(
                    dayNum,
                    dayMonth,
                    session.getGameName(),
                    time,
                    session.getScore(),
                    session.getAccuracy()
            ));
        }

        // Update the adapter with the new list
        adapter.updateData(newList);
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