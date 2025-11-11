package com.example.ambieye;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
// import android.widget.ImageView; // This was unused
import android.widget.TextView;
import android.widget.Toast;

// import androidx.appcompat.app.AppCompatActivity; // <-- 1. REMOVE THIS
import com.example.ambieye.BaseGameActivity; // <-- 2. ADD THIS

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// --- 3. EXTEND BaseGameActivity ---
public class MatchObjectActivity extends BaseGameActivity implements View.OnClickListener {

    private TextView scoreTextView, timerTextView, objectTextView;
    private Button choice1, choice2, choice3, choice4;
    // private ImageView backButton; // This was unused

    private int score = 0;
    private int currentRound = 0;
    private List<String> objectList;
    private Map<String, Character> objectMap;

    private CountDownTimer timer;

    // --- 4. ADD FIELDS FOR ACCURACY ---
    private int totalClicks = 0;
    private int correctClicks = 0;
    // --- END ADD ---

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); // --- 5. This now calls BaseGameActivity.onCreate()
        setContentView(R.layout.activity_match_object);

        scoreTextView = findViewById(R.id.scoreTextView);
        timerTextView = findViewById(R.id.timerTextView);
        objectTextView = findViewById(R.id.objectTextView);
        choice1 = findViewById(R.id.choice1);
        choice2 = findViewById(R.id.choice2);
        choice3 = findViewById(R.id.choice3);
        choice4 = findViewById(R.id.choice4);


        choice1.setOnClickListener(this);
        choice2.setOnClickListener(this);
        choice3.setOnClickListener(this);
        choice4.setOnClickListener(this);


        initializeGameData();
        startNewRound();
        startTimer();
    }

    private void initializeGameData() {
        objectMap = new HashMap<>();
        objectMap.put("APPLE", 'A');
        objectMap.put("BALL", 'B');
        objectMap.put("CAT", 'C');
        objectMap.put("DOG", 'D');
        objectMap.put("ELEPHANT", 'E');
        objectList = new ArrayList<>(objectMap.keySet());
        Collections.shuffle(objectList);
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
        if (currentRound >= objectList.size()) {
            endGame(); // All rounds finished
            return;
        }

        String currentObject = objectList.get(currentRound);
        char correctLetter = objectMap.get(currentObject);
        objectTextView.setText(currentObject);

        List<Character> choices = new ArrayList<>();
        choices.add(correctLetter);

        while (choices.size() < 4) {
            char randomLetter = (char) ('A' + Math.random() * ('Z' - 'A' + 1));
            if (randomLetter != correctLetter && !choices.contains(randomLetter)) {
                choices.add(randomLetter);
            }
        }

        Collections.shuffle(choices);

        choice1.setText(String.valueOf(choices.get(0)));
        choice2.setText(String.valueOf(choices.get(1)));
        choice3.setText(String.valueOf(choices.get(2)));
        choice4.setText(String.valueOf(choices.get(3)));
    }

    @Override
    public void onClick(View v) {
        totalClicks++; // --- 6. TRACK EVERY CLICK ---

        Button selectedButton = (Button) v;
        char selectedLetter = selectedButton.getText().charAt(0);
        String currentObject = objectList.get(currentRound);
        char correctLetter = objectMap.get(currentObject);

        if (selectedLetter == correctLetter) {
            // --- CORRECT CLICK ---
            correctClicks++; // --- 7. TRACK CORRECT CLICK ---
            score++;
            scoreTextView.setText("Score: " + score);
            Toast.makeText(this, "Correct!", Toast.LENGTH_SHORT).show(); // Added positive feedback
        } else {
            // --- WRONG CLICK ---
            Toast.makeText(this, "Wrong!", Toast.LENGTH_SHORT).show();
        }

        // Move to the next round regardless of the answer
        currentRound++;
        new Handler().postDelayed(this::startNewRound, 500);
    }

    // --- 8. THIS IS THE FINAL FIX ---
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