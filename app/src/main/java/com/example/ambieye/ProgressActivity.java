package com.example.ambieye;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.ambieye.api.ApiService;
import com.example.ambieye.api.RetrofitClient;
import com.example.ambieye.api.model.GameSessionResponse;
import com.google.android.material.progressindicator.LinearProgressIndicator;

// 1. ADD THESE IMPORTS (even if not used for date, they are good practice for parsing)
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProgressActivity extends AppCompatActivity {

    private LinearLayout layoutTodayGames;
    private TextView tvDate, tvGamesPlayed, tvAvgScore, tvAvgAccuracy, tvOverallProgress;
    private LinearProgressIndicator progressOverall;

    // --- ADDED FOR API ---
    private ApiService apiService;
    private int localUserId;
    // --- END ---

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        // --- Get User ID ---
        localUserId = getIntent().getIntExtra("LOCAL_USER_ID", -1);
        if (localUserId == -1) {
            Toast.makeText(this, "Error: User ID not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // --- Init API ---
        apiService = RetrofitClient.getApiService();

        // Set up the Toolbar for back navigation
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.progress_title);
        }

        tvDate = findViewById(R.id.tvDate);
        tvGamesPlayed = findViewById(R.id.tvGamesPlayed);
        tvAvgScore = findViewById(R.id.tvAvgScore);
        tvAvgAccuracy = findViewById(R.id.tvAvgAccuracy);
        tvOverallProgress = findViewById(R.id.tvOverallProgress);
        progressOverall = findViewById(R.id.progressOverall);
        layoutTodayGames = findViewById(R.id.layoutTodayGames);

        // Set today's date
        String currentDate = new SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(new Date());
        tvDate.setText(currentDate);

        // --- LOAD DATA FROM API ---
        loadGameData();
    }

    private String getAuthToken() {
        SharedPreferences prefs = getSharedPreferences("EyeNovaPrefs", MODE_PRIVATE);
        return prefs.getString("AUTH_TOKEN", null);
    }

    private void loadGameData() {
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
                    // This will now be called correctly once GameSessionResponse is fixed
                    updateUI(sessions);
                } else {
                    Toast.makeText(ProgressActivity.this, "Failed to load progress.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<GameSessionResponse>> call, @NonNull Throwable t) {
                // This will no longer fail due to date parsing
                Toast.makeText(ProgressActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI(List<GameSessionResponse> sessions) {
        // Clear any old views
        layoutTodayGames.removeAllViews();

        if (sessions.isEmpty()) {
            tvGamesPlayed.setText("0");
            tvAvgScore.setText("0");
            tvAvgAccuracy.setText("0%");
            tvOverallProgress.setText("0 of 12 games completed (0%)");
            progressOverall.setProgress(0);
            return;
        }

        int gamesPlayed = sessions.size();
        int totalScore = 0;
        float totalAccuracy = 0;

        // This loop does not use the date, so it was never the problem.
        for (GameSessionResponse session : sessions) {
            totalScore += session.getScore();
            totalAccuracy += session.getAccuracy();

            // Add game to the "Today's Games" list
            addGame(
                    session.getGameName(),
                    session.getScore(),
                    session.getAccuracy(),
                    String.format(Locale.getDefault(), "%.1f min", session.getDurationSeconds() / 60.0f)
            );
        }

        int avgScore = totalScore / gamesPlayed;
        float avgAccuracy = totalAccuracy / gamesPlayed;

        // Example "totalGames" is 12, you can change this
        int totalGames = 12;
        int progressPercent = 0;
        if (totalGames > 0) { // Avoid division by zero
            progressPercent = (gamesPlayed * 100) / totalGames;
        }

        tvGamesPlayed.setText(String.valueOf(gamesPlayed));
        tvAvgScore.setText(String.valueOf(avgScore));
        tvAvgAccuracy.setText(String.format(Locale.getDefault(), "%.0f%%", avgAccuracy));
        tvOverallProgress.setText(String.format(Locale.getDefault(), "%d of %d games completed (%d%%)", gamesPlayed, totalGames, progressPercent));
        progressOverall.setProgress(progressPercent);
    }

    private void addGame(String name, int score, float accuracy, String time) {
        View gameView = LayoutInflater.from(this).inflate(R.layout.item_game_progress, layoutTodayGames, false);

        TextView tvGameName = gameView.findViewById(R.id.tvGameName);
        TextView tvScore = gameView.findViewById(R.id.tvScore);
        TextView tvTime = gameView.findViewById(R.id.tvTime);
        TextView tvAccuracy = gameView.findViewById(R.id.tvAccuracy);
        ProgressBar progressBar = gameView.findViewById(R.id.progressBarGame);

        tvGameName.setText(name);
        tvScore.setText("Score: " + score);
        tvTime.setText(time);
        tvAccuracy.setText(String.format(Locale.getDefault(), "%.0f%%", accuracy));
        progressBar.setProgress((int) accuracy); // Cast float to int for progress bar

        layoutTodayGames.addView(gameView);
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