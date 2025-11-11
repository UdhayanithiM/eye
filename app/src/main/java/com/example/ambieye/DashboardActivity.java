package com.example.ambieye;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

// --- ADD DATABASE IMPORTS ---
import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
// --- END IMPORTS ---

public class DashboardActivity extends AppCompatActivity {

    private CardView cardActivities, cardProgress, cardReminders, cardReview, cardQueries, cardHistory;
    private ImageButton settingsBtn;
    private TextView usernameText;

    // --- REMOVED old currentUser variable ---

    // --- ADD DB, EXECUTOR, AND USER ID ---
    private AppDatabase db;
    private ExecutorService executor;
    private int localUserId;
    private UserEntity currentUserEntity; // To store the loaded user

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // --- Get the LOCAL_USER_ID passed from LoginActivity ---
        localUserId = getIntent().getIntExtra("LOCAL_USER_ID", -1);
        if (localUserId == -1) {
            Toast.makeText(this, "Error: User ID not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // --- Initialize DB and Executor ---
        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();

        // --- Find all views by their ID ---
        cardActivities = findViewById(R.id.cardActivities);
        cardProgress = findViewById(R.id.cardProgress);
        cardReminders = findViewById(R.id.cardReminders);
        cardReview = findViewById(R.id.cardReview);
        cardQueries = findViewById(R.id.cardQueries);
        cardHistory = findViewById(R.id.cardHistory);
        settingsBtn = findViewById(R.id.settingsBtn);
        usernameText = findViewById(R.id.usernameText);

        // --- Load user data from DB ---
        loadPatientInfo();

        // --- Click listener for settings button ---
        settingsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, SettingsActivity.class);
            // --- PASS THE LOCAL_USER_ID, NOT THE OLD OBJECT ---
            intent.putExtra("LOCAL_USER_ID", localUserId);
            startActivity(intent);
        });

        // --- Click listeners for the 6 cards ---
        cardActivities.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, GamesDashboardActivity.class);
            startActivity(intent);
        });

        // --- THIS IS THE FIX ---
        cardProgress.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ProgressActivity.class);
            // We must send the user ID to the next screen
            intent.putExtra("LOCAL_USER_ID", localUserId);
            startActivity(intent);
        });
        // --- END OF FIX ---

        cardReminders.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ReminderActivity.class);
            startActivity(intent);
        });

        cardReview.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ReviewDatesActivity.class);
            startActivity(intent);
        });

        cardQueries.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, QueriesActivity.class);
            // We must send the user ID to the next screen
            intent.putExtra("LOCAL_USER_ID", localUserId);
            startActivity(intent);
        });

        // --- THIS IS THE FIX ---
        cardHistory.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, HistoryActivity.class);
            // We must send the user ID to the next screen
            intent.putExtra("LOCAL_USER_ID", localUserId);
            startActivity(intent);
        });
        // --- END OF FIX ---
    }

    private void loadPatientInfo() {
        executor.execute(() -> {
            // Get user from local database
            currentUserEntity = db.userDao().findById(localUserId);

            runOnUiThread(() -> {
                if (currentUserEntity != null) {
                    usernameText.setText(currentUserEntity.fullName);
                } else {
                    usernameText.setText("Patient"); // Fallback
                }
            });
        });
    }

    // --- ADD onResume ---
    // This will refresh the username if it's changed in SettingsActivity
    @Override
    protected void onResume() {
        super.onResume();
        // Reload info in case it changed
        loadPatientInfo();
    }
}