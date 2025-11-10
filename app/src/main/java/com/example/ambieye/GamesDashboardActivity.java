package com.example.ambieye;

import android.os.Bundle;
// --- FIX 1: Import the correct MaterialToolbar class ---
import com.google.android.material.appbar.MaterialToolbar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class GamesDashboardActivity extends AppCompatActivity {

    private RecyclerView gamesRecyclerView;
    private GameAdapter gameAdapter;
    private List<Game> gameList = new ArrayList<>();
    // The three Button fields were removed

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_games_dashboard);

        gamesRecyclerView = findViewById(R.id.gamesRecyclerView);

        // --- NEW MODERN CODE ---
        TabLayout tabLayout = findViewById(R.id.tabLayout);

        // --- FIX 2: Change the variable type to MaterialToolbar ---
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish()); // Handles back button click
        // --- END NEW CODE ---

        gameAdapter = new GameAdapter(this, gameList);
        gamesRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        gamesRecyclerView.setAdapter(gameAdapter);

        // Load initial games (the first tab)
        loadIdentifyGames();
        // highlightTab() call was removed

        // Old backButton listener was removed (handled by toolbar)

        // Old tab OnClickListeners were removed

        // --- NEW MODERN CODE ---
        // Add the listener for tab selection
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0: // Identify
                        loadIdentifyGames();
                        break;
                    case 1: // Movement
                        loadMovementGames();
                        break;
                    case 2: // Cognitive
                        loadCognitiveGames();
                        break;
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });
        // --- END NEW CODE ---
    }

    // The highlightTab() method was removed

    private void runLayoutAnimation(final RecyclerView recyclerView) {
        // Animation temporarily removed to fix crash
        gameAdapter.notifyDataSetChanged();
    }

    private void loadIdentifyGames() {
        gameList.clear();
        gameList.add(new Game("Select the colored balls", "Identify and select balls based on their specific colors.", "Identify", SelectColoredBallsActivity.class));
        gameList.add(new Game("Select the alphabet", "Practice letter recognition by selecting the correct alphabets.", "Identify", SelectAlphabetActivity.class));
        gameList.add(new Game("Select the correct object for the alphabets", "Match objects with their corresponding starting letters.", "Identify", MatchObjectActivity.class));
        gameList.add(new Game("Identify the symbol", "Recognize and select various symbols shown on screen.", "Identify", IdentifySymbolActivity.class));
        gameList.add(new Game("Identify the color of the object", "Name the correct color of different displayed objects.", "Identify", IdentifyColorActivity.class));
        runLayoutAnimation(gamesRecyclerView);
    }

    private void loadMovementGames() {
        gameList.clear();
        gameList.add(new Game("Follow the ball in clockwise direction", "Track a moving ball with your eyes in clockwise pattern.", "Movement", FollowBallClockwiseActivity.class));
        gameList.add(new Game("Follow the ball in anti-clockwise direction", "Track a moving ball in counter-clockwise pattern.", "Movement", FollowBallAntiClockwiseActivity.class));
        gameList.add(new Game("Eyeball movement", "Exercise your eye muscles with guided movement patterns.", "Movement", EyeballMovementActivity.class));
        gameList.add(new Game("Direction of the target", "Identify which direction targets are moving across the screen.", "Movement", DirectionOfTheTargetActivity.class));
        runLayoutAnimation(gamesRecyclerView);
    }

    private void loadCognitiveGames() {
        gameList.clear();
        gameList.add(new Game("Find the characters", "Locate specific characters hidden within a complex display.", "Cognitive", FindTheCharactersActivity.class));
        gameList.add(new Game("Count and choose", "Count the number of objects and select the correct answer.", "Cognitive", CountAndChooseActivity.class));
        gameList.add(new Game("Match the following", "Connect related items by finding their corresponding pairs.", "Cognitive", MatchTheFollowingActivity.class));
        runLayoutAnimation(gamesRecyclerView);
    }
}