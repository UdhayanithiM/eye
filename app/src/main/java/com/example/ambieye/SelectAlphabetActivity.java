package com.example.ambieye;

import android.app.AlertDialog; // <-- 1. REMOVE THIS
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast; // <-- 2. ADD THIS

// import androidx.appcompat.app.AppCompatActivity; // <-- 3. REMOVE THIS
import com.example.ambieye.BaseGameActivity; // <-- 4. ADD THIS
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// --- 5. EXTEND BaseGameActivity ---
public class SelectAlphabetActivity extends BaseGameActivity {

    private TextView scoreTextView, timerTextView, instructionTextView;
    private GridLayout lettersGrid;

    private int score = 0;
    private int currentRound = 0;
    private char[] lettersToFind = {'A', 'B', 'C', 'D', 'E'};
    private char correctLetter;

    private CountDownTimer timer;

    // --- 6. ADD FIELDS FOR ACCURACY ---
    private int totalClicks = 0;
    private int correctClicks = 0;
    // --- END ADD ---

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); // --- 7. This now calls BaseGameActivity.onCreate()
        setContentView(R.layout.activity_select_alphabet);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        scoreTextView = findViewById(R.id.scoreTextView);
        timerTextView = findViewById(R.id.timerTextView);
        instructionTextView = findViewById(R.id.instructionTextView);
        lettersGrid = findViewById(R.id.lettersGrid);

        startNewRound();
        startTimer();
    }

    private void startTimer() {
        // BaseGameActivity.startTime was set in super.onCreate()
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
        if (currentRound >= lettersToFind.length) {
            endGame(); // All rounds finished
            return;
        }

        correctLetter = lettersToFind[currentRound];
        instructionTextView.setText("Select the Letter " + correctLetter);

        lettersGrid.removeAllViews();
        generateLetters();
    }

    private void generateLetters() {
        // Your existing generateLetters logic is fine.
        List<Character> letters = new ArrayList<>();
        for (int i = 0; i < 5; i++) { // Add 5 correct letters
            letters.add(correctLetter);
        }
        for (int i = 0; i < 20; i++) { // Add 20 random incorrect letters
            char randomLetter;
            do {
                randomLetter = (char) ('A' + Math.random() * ('Z' - 'A' + 1));
            } while (randomLetter == correctLetter);
            letters.add(randomLetter);
        }

        Collections.shuffle(letters);

        for (char letter : letters) {
            TextView letterView = new TextView(this);
            letterView.setText(String.valueOf(letter));
            letterView.setTextSize(24);
            letterView.setGravity(Gravity.CENTER);
            letterView.setTextColor(getResources().getColor(R.color.black)); // Make sure R.color.black exists
            letterView.setOnClickListener(this::onLetterClicked);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = 0;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            letterView.setLayoutParams(params);

            lettersGrid.addView(letterView);
        }
    }

    public void onLetterClicked(View view) {
        TextView clickedLetter = (TextView) view;

        totalClicks++; // --- 8. TRACK EVERY CLICK ---

        if (clickedLetter.getText().charAt(0) == correctLetter) {
            // --- CORRECT CLICK ---
            correctClicks++; // --- 9. TRACK CORRECT CLICK ---
            score++;
            scoreTextView.setText("Score: " + score);
            clickedLetter.setVisibility(View.INVISIBLE);
            checkIfRoundOver();
        } else {
            // --- WRONG CLICK ---
            Toast.makeText(this, "Wrong!", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkIfRoundOver() {
        boolean allFound = true;
        for (int i = 0; i < lettersGrid.getChildCount(); i++) {
            TextView letterView = (TextView) lettersGrid.getChildAt(i);
            if (letterView.getText().charAt(0) == correctLetter && letterView.getVisibility() == View.VISIBLE) {
                allFound = false;
                break;
            }
        }

        if (allFound) {
            currentRound++;
            Toast.makeText(this, "Round Cleared!", Toast.LENGTH_SHORT).show();
            new Handler().postDelayed(this::startNewRound, 1000); // 1-second delay
        }
    }

    // --- 10. THIS IS THE FINAL FIX ---
    private void endGame() {
        if (timer != null) {
            timer.cancel();
        }

        // Calculate accuracy
        float accuracy = (totalClicks == 0) ? 0 : ((float) correctClicks / totalClicks) * 100;

        // Call the method from BaseGameActivity to save and show dialog
        showEndGameDialog(score, accuracy);
    }
    // --- END OF FIX ---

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