package com.example.ambieye;

import android.app.AlertDialog; // <-- 1. REMOVED THIS
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView; // <-- 2. REMOVED THIS (unused)
import android.widget.TextView;
import android.widget.Toast;

// import androidx.appcompat.app.AppCompatActivity; // <-- 3. REMOVED THIS
import com.example.ambieye.BaseGameActivity; // <-- 4. ADDED THIS

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// --- 5. EXTEND BaseGameActivity ---
public class FindTheCharactersActivity extends BaseGameActivity {

    private TextView scoreTextView, timerTextView, instructionTextView;
    private GridLayout charactersGrid;
    // private ImageView backButton; // <-- 6. REMOVED THIS (unused)

    private int score = 0;
    private int currentRound = 0;
    private char[] charactersToFind = {'A', 'B', 'C', 'D', 'E'};
    private char correctCharacter;
    private int correctCharacterCount = 0;

    private CountDownTimer timer;

    // --- 7. ADD FIELDS FOR ACCURACY ---
    private int totalClicks = 0;
    private int correctClicks = 0;
    // --- END ADD ---

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); // --- 8. This now calls BaseGameActivity.onCreate()
        setContentView(R.layout.activity_find_the_characters);

        scoreTextView = findViewById(R.id.scoreTextView);
        timerTextView = findViewById(R.id.timerTextView);
        instructionTextView = findViewById(R.id.instructionTextView);
        charactersGrid = findViewById(R.id.charactersGrid);

        startNewRound();
        startTimer();
    }

    private void startTimer() {
        // BaseGameActivity.startTime was set in super.onCreate()
        timer = new CountDownTimer(30000, 1000) {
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
        if (currentRound >= charactersToFind.length) {
            endGame(); // All rounds finished
            return;
        }

        correctCharacter = charactersToFind[currentRound];
        instructionTextView.setText("Find all the letter " + correctCharacter + "'s");

        charactersGrid.removeAllViews();
        generateCharacters();
    }

    private void generateCharacters() {
        // Your existing generateCharacters logic is fine.
        List<Character> characters = new ArrayList<>();
        correctCharacterCount = 0;
        for (int i = 0; i < 5; i++) { // Add 5 correct characters
            characters.add(correctCharacter);
            correctCharacterCount++;
        }
        for (int i = 0; i < 59; i++) { // Add 59 random incorrect characters
            char randomChar;
            do {
                randomChar = (char) ('A' + Math.random() * ('Z' - 'A' + 1));
            } while (randomChar == correctCharacter);
            characters.add(randomChar);
        }

        Collections.shuffle(characters);

        for (char character : characters) {
            TextView charView = new TextView(this);
            charView.setText(String.valueOf(character));
            charView.setTextSize(20);
            charView.setGravity(Gravity.CENTER);
            charView.setOnClickListener(this::onCharacterClicked);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = 0;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            charView.setLayoutParams(params);

            charactersGrid.addView(charView);
        }
    }

    public void onCharacterClicked(View view) {
        totalClicks++; // --- 9. TRACK EVERY CLICK ---

        TextView clickedChar = (TextView) view;
        if (clickedChar.getText().charAt(0) == correctCharacter) {
            // --- CORRECT CLICK ---
            correctClicks++; // --- 10. TRACK CORRECT CLICK ---
            score++;
            scoreTextView.setText("Score: " + score);
            clickedChar.setVisibility(View.INVISIBLE);
            correctCharacterCount--;
            checkIfRoundOver();
        } else {
            // --- WRONG CLICK ---
            Toast.makeText(this, "Wrong!", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkIfRoundOver() {
        if (correctCharacterCount == 0) {
            currentRound++;
            Toast.makeText(this, "Round Cleared!", Toast.LENGTH_SHORT).show();
            new Handler().postDelayed(this::startNewRound, 1000); // 1-second delay
        }
    }

    // --- 11. THIS IS THE FINAL FIX ---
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
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }
    }
}