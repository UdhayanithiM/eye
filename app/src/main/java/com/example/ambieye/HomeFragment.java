package com.example.ambieye;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeFragment extends Fragment {

    private CardView cardActivities, cardProgress, cardReminders, cardReview, cardQueries, cardHistory;
    private ImageButton settingsBtn;
    private TextView usernameText;

    private AppDatabase db;
    private ExecutorService executor;
    private int localUserId;
    private UserEntity currentUserEntity;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Get the User ID from the Activity that hosts this fragment
        if (getActivity() != null) {
            localUserId = getActivity().getIntent().getIntExtra("LOCAL_USER_ID", -1);
        }

        if (localUserId == -1) {
            Toast.makeText(getContext(), "Error: User ID not found.", Toast.LENGTH_LONG).show();
            // Optionally close the activity
            if (getActivity() != null) getActivity().finish();
        }

        // Initialize DB and Executor
        db = AppDatabase.getDatabase(getContext());
        executor = Executors.newSingleThreadExecutor();

        // Find all views by their ID *within the fragment's view*
        cardActivities = view.findViewById(R.id.cardActivities);
        cardProgress = view.findViewById(R.id.cardProgress);
        cardReminders = view.findViewById(R.id.cardReminders);
        cardReview = view.findViewById(R.id.cardReview);
        cardQueries = view.findViewById(R.id.cardQueries);
        cardHistory = view.findViewById(R.id.cardHistory);
        settingsBtn = view.findViewById(R.id.settingsBtn);
        usernameText = view.findViewById(R.id.usernameText);

        // Load user data from DB
        loadPatientInfo();

        // Set click listeners
        settingsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), SettingsActivity.class);
            intent.putExtra("LOCAL_USER_ID", localUserId);
            startActivity(intent);
        });

        cardActivities.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), GamesDashboardActivity.class);
            startActivity(intent);
        });

        cardProgress.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ProgressActivity.class);
            intent.putExtra("LOCAL_USER_ID", localUserId);
            startActivity(intent);
        });

        cardReminders.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ReminderActivity.class);
            startActivity(intent);
        });

        cardReview.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ReviewDatesActivity.class);
            startActivity(intent);
        });

        cardQueries.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), QueriesActivity.class);
            intent.putExtra("LOCAL_USER_ID", localUserId);
            startActivity(intent);
        });

        cardHistory.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), HistoryActivity.class);
            intent.putExtra("LOCAL_USER_ID", localUserId);
            startActivity(intent);
        });

        return view;
    }

    private void loadPatientInfo() {
        executor.execute(() -> {
            currentUserEntity = db.userDao().findById(localUserId);
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (currentUserEntity != null) {
                        // Set the name to "Hello, [Name]"
                        usernameText.setText(currentUserEntity.fullName);
                    } else {
                        usernameText.setText("Patient"); // Fallback
                    }
                });
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Reload info in case it changed
        loadPatientInfo();
    }
}