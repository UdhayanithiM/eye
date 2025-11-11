package com.example.ambieye;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
// import android.widget.Button; // No longer using Button
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MatchTheFollowingActivity extends AppCompatActivity {

    private TextView scoreTextView, timerTextView;
    private LinearLayout column1, column2;

    private int score = 0;
    private View selectedView = null; // This will be the layout (image + text)
    private int matchedPairs = 0;

    private Map<String, String> pairs;
    private List<String> column1Items;
    private List<String> column2Items;

    // This map will hold the drawable for each name
    private Map<String, Integer> itemImages;

    private CountDownTimer timer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_the_following);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Match the Following");
        }

        scoreTextView = findViewById(R.id.scoreTextView);
        timerTextView = findViewById(R.id.timerTextView);
        column1 = findViewById(R.id.column1);
        column2 = findViewById(R.id.column2);

        initializeGameData();
        startNewRound();
        startTimer();
    }

    // --- THIS IS THE CORRECTED METHOD ---
    // It now uses names and images that are in your 'drawable' folder
    private void initializeGameData() {
        pairs = new HashMap<>();
        pairs.put("Heart", "Heart");
        pairs.put("Star", "Star");
        pairs.put("Music", "Music");
        pairs.put("Bell", "Bell");
        pairs.put("Circle", "Circle");

        itemImages = new HashMap<>();
        itemImages.put("Heart", R.drawable.ic_heart);
        itemImages.put("Star", R.drawable.ic_star);
        itemImages.put("Music", R.drawable.ic_music_note);
        itemImages.put("Bell", R.drawable.ic_bell);
        itemImages.put("Circle", R.drawable.ic_circle);
    }
    // --- END OF FIX ---

    private void startTimer() {
        timer = new CountDownTimer(60000, 1000) {
            public void onTick(long millisUntilFinished) {
                timerTextView.setText("Time: " + millisUntilFinished / 1000 + "s");
            }

            public void onFinish() {
                timerTextView.setText("Time: 0s");
                endGame();
            }
        }.start();
    }

    private void startNewRound() {
        column1.removeAllViews();
        column2.removeAllViews();
        selectedView = null;
        matchedPairs = 0;

        column1Items = new ArrayList<>(pairs.keySet());
        column2Items = new ArrayList<>(pairs.values());

        Collections.shuffle(column1Items);
        Collections.shuffle(column2Items);

        for (String item : column1Items) {
            addItemToLayout(column1, item);
        }
        for (String item : column2Items) {
            addItemToLayout(column2, item);
        }
    }

    private void addItemToLayout(LinearLayout columnLayout, String text) {
        // Create a vertical LinearLayout to hold the image and text
        LinearLayout itemLayout = new LinearLayout(this);
        itemLayout.setOrientation(LinearLayout.VERTICAL);
        itemLayout.setGravity(Gravity.CENTER_HORIZONTAL);
        itemLayout.setPadding(8, 16, 8, 16);

        // --- Create the ImageView ---
        ImageView imageView = new ImageView(this);
        Integer imageRes = itemImages.get(text);
        if (imageRes != null) {
            imageView.setImageResource(imageRes);
        } else {
            imageView.setImageResource(R.drawable.ic_game_placeholder); // Default image
        }
        // Set image size
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(150, 150);
        imageView.setLayoutParams(imageParams);
        itemLayout.addView(imageView); // Add image to layout

        // --- Create the TextView ---
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setGravity(Gravity.CENTER);
        textView.setPadding(0, 8, 0, 0);
        itemLayout.addView(textView); // Add text to layout

        // --- Important: Set the text as a TAG on the layout ---
        itemLayout.setTag(text);

        // Set the click listener
        itemLayout.setOnClickListener(this::onItemClick);

        // Add the new item to the main column
        columnLayout.addView(itemLayout);
    }


    public void onItemClick(View view) {
        // The view is the LinearLayout we clicked
        if (selectedView == null) {
            // This is the first item clicked
            selectedView = view;
            selectedView.setBackgroundColor(Color.LTGRAY); // Highlight selection
        } else {
            // This is the second item clicked

            // Get the text from the TAGs
            String selectedText1 = selectedView.getTag().toString();
            String selectedText2 = view.getTag().toString();

            if (pairs.get(selectedText1) != null && pairs.get(selectedText1).equals(selectedText2)) {
                // --- MATCH ---
                score++;
                matchedPairs++;
                scoreTextView.setText("Score: " + score);

                // Hide both items
                selectedView.setVisibility(View.INVISIBLE);
                view.setVisibility(View.INVISIBLE);

                selectedView = null; // Reset selection

                if (matchedPairs == pairs.size()) {
                    Toast.makeText(this, "Round Cleared!", Toast.LENGTH_SHORT).show();
                    new Handler().postDelayed(this::startNewRound, 1000);
                }
            } else {
                // --- NO MATCH ---
                Toast.makeText(this, "Wrong Match!", Toast.LENGTH_SHORT).show();
                // Remove highlight from the first selection
                selectedView.setBackgroundColor(Color.TRANSPARENT);
                selectedView = null; // Reset selection
            }
        }
    }

    private void endGame() {
        timer.cancel();
        new AlertDialog.Builder(this)
                .setTitle("Game Over!")
                .setMessage("Your score: " + score)
                .setPositiveButton("OK", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }
    }
}