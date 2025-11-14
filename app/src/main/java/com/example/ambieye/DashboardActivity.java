package com.example.ambieye;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
// import com.google.android.material.floatingactionbutton.FloatingActionButton; // <-- REMOVED

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DashboardActivity extends AppCompatActivity {

    private CardView cardActivities, cardProgress, cardReminders, cardReview, cardQueries, cardHistory;
    private ImageButton settingsBtn;
    private TextView usernameText;

    private BottomNavigationView bottomNav;
    // private FloatingActionButton fabAdd; // <-- REMOVED

    // Database
    private AppDatabase db;
    private ExecutorService executor;
    private int localUserId;
    private UserEntity currentUserEntity;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Get user ID from LoginActivity
        localUserId = getIntent().getIntExtra("LOCAL_USER_ID", -1);
        if (localUserId == -1) {
            Toast.makeText(this, "Error: User ID not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Init DB + Executor
        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();

        // UI References
        initViews();

        // Load user name
        loadPatientInfo();

        // Buttons
        setupCardClickEvents();
        setupBottomNav();
        // setupFabButton(); // <-- REMOVED
    }


    private void initViews() {
        cardActivities = findViewById(R.id.cardActivities);
        cardProgress = findViewById(R.id.cardProgress);
        cardReminders = findViewById(R.id.cardReminders);
        cardReview = findViewById(R.id.cardReview);
        cardQueries = findViewById(R.id.cardQueries);
        cardHistory = findViewById(R.id.cardHistory);

        settingsBtn = findViewById(R.id.settingsBtn);
        usernameText = findViewById(R.id.usernameText);

        bottomNav = findViewById(R.id.bottomNav);
        // fabAdd = findViewById(R.id.fabAdd); // <-- REMOVED

        // Settings link
        settingsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, SettingsActivity.class);
            intent.putExtra("LOCAL_USER_ID", localUserId);
            startActivity(intent);
        });
    }


    private void setupCardClickEvents() {

        cardActivities.setOnClickListener(v ->
                startActivity(new Intent(this, GamesDashboardActivity.class)));

        cardProgress.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProgressActivity.class);
            intent.putExtra("LOCAL_USER_ID", localUserId);
            startActivity(intent);
        });

        cardReminders.setOnClickListener(v ->
                startActivity(new Intent(this, ReminderActivity.class)));

        cardReview.setOnClickListener(v ->
                startActivity(new Intent(this, ReviewDatesActivity.class)));

        cardQueries.setOnClickListener(v -> {
            Intent intent = new Intent(this, QueriesActivity.class);
            intent.putExtra("LOCAL_USER_ID", localUserId);
            startActivity(intent);
        });

        cardHistory.setOnClickListener(v -> {
            Intent intent = new Intent(this, HistoryActivity.class);
            intent.putExtra("LOCAL_USER_ID", localUserId);
            startActivity(intent);
        });
    }


    private void setupBottomNav() {

        bottomNav.setSelectedItemId(R.id.nav_home);

        // --- MODIFICATION: Removed all calls to finish() ---
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                return true; // We are already here
            }

            if (id == R.id.nav_games) {
                startActivity(new Intent(this, GamesDashboardActivity.class));
                overridePendingTransition(0, 0); // No animation
                // finish(); // <-- REMOVED (This was the bug)
                return true;
            }

            if (id == R.id.nav_profile) {
                // MODIFICATION: Your menu goes to nav_profile, but your code
                // was checking for ProfileActivity.class.
                // Your settings button goes to SettingsActivity.java, so I
                // will assume "Profile" and "Settings" are the same page.
                Intent i = new Intent(this, SettingsActivity.class);
                i.putExtra("LOCAL_USER_ID", localUserId);
                startActivity(i);
                overridePendingTransition(0, 0); // No animation
                // finish(); // <-- REMOVED (This was the bug)
                return true;
            }

            if (id == R.id.nav_help) {
                // You have not created HelpActivity yet.
                Toast.makeText(this, "Help Activity not created", Toast.LENGTH_SHORT).show();
                return false; // Return false because it's not implemented
            }

            return false;
        });
    }

    /* // <-- ENTIRE METHOD REMOVED
    private void setupFabButton() {
        fabAdd.setOnClickListener(v -> {
            // You have not created AddTaskActivity yet.
            Toast.makeText(this, "Add Task Activity not created", Toast.LENGTH_SHORT).show();
        });
    }
    */

    private void loadPatientInfo() {
        executor.execute(() -> {
            currentUserEntity = db.userDao().findById(localUserId);

            runOnUiThread(() -> usernameText.setText(
                    currentUserEntity != null ? currentUserEntity.fullName : "Patient"
            ));
        });
    }


    @Override
    protected void onResume() {
        super.onResume();
        // MODIFICATION: When we return from another activity (like Games),
        // this will reset the bottom menu to show "Home" as selected.
        bottomNav.setSelectedItemId(R.id.nav_home);
        loadPatientInfo();
    }
}