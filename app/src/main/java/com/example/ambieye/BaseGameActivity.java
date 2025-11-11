package com.example.ambieye;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ambieye.api.ApiService;
import com.example.ambieye.api.RetrofitClient;
import com.example.ambieye.api.model.GameSessionRequest;
import com.example.ambieye.api.model.GameSessionResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * A base class for all game activities.
 * It provides a simple method to save the game result to the backend.
 */
public abstract class BaseGameActivity extends AppCompatActivity {

    private ApiService apiService;
    protected String gameName; // Game activities will set this
    protected long startTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        apiService = RetrofitClient.getApiService();

        // Get the game name passed from GameIntroActivity
        gameName = getIntent().getStringExtra("GAME_TITLE");
        if (gameName == null) {
            gameName = "Unknown Game";
        }

        // Record the start time of the game
        startTime = System.currentTimeMillis();
    }

    /**
     * Calculates duration and saves the game result to the backend.
     * @param finalScore The user's final score.
     * @param finalAccuracy The user's accuracy (0-100).
     */
    protected void saveGameResult(int finalScore, float finalAccuracy) {
        String authToken = getAuthToken();
        if (authToken == null) {
            Toast.makeText(this, "Error: Not logged in. Score not saved.", Toast.LENGTH_SHORT).show();
            return; // Can't save if not logged in
        }

        // Calculate duration
        long endTime = System.currentTimeMillis();
        int durationInSeconds = (int) ((endTime - startTime) / 1000);

        GameSessionRequest request = new GameSessionRequest(
                this.gameName,
                finalScore,
                finalAccuracy,
                durationInSeconds
        );

        apiService.postGameSession(authToken, request).enqueue(new Callback<GameSessionResponse>() {
            @Override
            public void onResponse(@NonNull Call<GameSessionResponse> call, @NonNull Response<GameSessionResponse> response) {
                if (response.isSuccessful()) {
                    Log.d("BaseGameActivity", "Game session saved: " + gameName);
                } else {
                    Log.e("BaseGameActivity", "Failed to save session: " + response.message());
                }
            }

            @Override
            public void onFailure(@NonNull Call<GameSessionResponse> call, @NonNull Throwable t) {
                Log.e("BaseGameActivity", "Network error saving session: " + t.getMessage());
            }
        });
    }

    private String getAuthToken() {
        SharedPreferences prefs = getSharedPreferences("EyeNovaPrefs", MODE_PRIVATE);
        return prefs.getString("AUTH_TOKEN", null);
    }

    /**
     * A helper method to show a standard end-game dialog.
     * This method automatically saves the game result.
     * @param score The final score to display and save.
     * @param accuracy The final accuracy to save.
     */
    protected void showEndGameDialog(int score, float accuracy) {
        // --- THIS IS THE FIX ---
        // Save the result *before* showing the dialog
        saveGameResult(score, accuracy);
        // --- END OF FIX ---

        new AlertDialog.Builder(this)
                .setTitle("Game Over!")
                .setMessage("Your score: " + score)
                .setPositiveButton("OK", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }
}