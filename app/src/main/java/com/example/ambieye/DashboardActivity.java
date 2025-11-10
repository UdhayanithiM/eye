package com.example.ambieye;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton; // <-- Import ImageButton
import android.widget.TextView;     // <-- Import TextView
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class DashboardActivity extends AppCompatActivity {

    private CardView cardActivities, cardProgress, cardReminders, cardReview, cardQueries, cardHistory;
    private ImageButton settingsBtn; // Variable for the settings button
    private TextView usernameText;   // Variable for the username
    private SignUpActivity.User currentUser; // Variable to hold the logged-in user

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // --- Get the User object passed from LoginActivity ---
        currentUser = (SignUpActivity.User) getIntent().getSerializableExtra("USER");

        // --- Find all views by their ID ---
        cardActivities = findViewById(R.id.cardActivities);
        cardProgress = findViewById(R.id.cardProgress);
        cardReminders = findViewById(R.id.cardReminders);
        cardReview = findViewById(R.id.cardReview);
        cardQueries = findViewById(R.id.cardQueries);
        cardHistory = findViewById(R.id.cardHistory);

        settingsBtn = findViewById(R.id.settingsBtn);   // Find the settings button
        usernameText = findViewById(R.id.usernameText); // Find the username text view

        // --- Set the username on the dashboard ---
        if (currentUser != null) {
            usernameText.setText(currentUser.name);
        }

        // --- FIX #1: This is the corrected click listener ---
        settingsBtn.setOnClickListener(v -> {
            // It now correctly opens SettingsActivity.java (the Patient Settings Page)
            Intent intent = new Intent(DashboardActivity.this, SettingsActivity.class);
            // Pass the current user's data to the settings page
            intent.putExtra("USER", currentUser);
            startActivity(intent);
        });

        // --- Click listeners for the 6 cards (your original code) ---
        cardActivities.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, GamesDashboardActivity.class);
            startActivity(intent);
        });

        cardProgress.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ProgressActivity.class);
            startActivity(intent);
        });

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
            startActivity(intent);
        });

        // --- FIX #2: Removed the incorrect note. HistoryActivity.java exists. ---
        cardHistory.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, HistoryActivity.class);
            startActivity(intent);
        });
    }
}