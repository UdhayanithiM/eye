package com.example.ambieye;

import android.app.AlertDialog; // <-- 1. REMOVE THIS
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

// import androidx.appcompat.app.AppCompatActivity; // <-- 2. REMOVE THIS
import com.example.ambieye.BaseGameActivity; // <-- 3. ADD THIS
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// --- 4. EXTEND BaseGameActivity ---
public class IdentifyColorActivity extends BaseGameActivity implements View.OnClickListener {

    private TextView scoreTextView, timerTextView;
    private ImageView objectImageView;
    private Button choice1, choice2, choice3, choice4;

    private int score = 0;
    private int currentRound = 0;
    private List<String> colorNameList;
    private Map<String, Integer> colorMap;

    private CountDownTimer timer;

    // --- 5. ADD FIELDS FOR ACCURACY ---
    private int totalClicks = 0;
    private int correctClicks = 0;
    // --- END ADD ---

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); // --- 6. This now calls BaseGameActivity.onCreate()
        setContentView(R.layout.activity_identify_color);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Identify the Color");
        }

        scoreTextView = findViewById(R.id.scoreTextView);
        timerTextView = findViewById(R.id.timerTextView);
        objectImageView = findViewById(R.id.objectImageView);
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
        colorMap = new HashMap<>();
        colorMap.put("Red", R.drawable.ball_red);
        colorMap.put("Green", R.drawable.ball_green);
        colorMap.put("Blue", R.drawable.ball_blue);
        colorMap.put("Yellow", R.drawable.ball_yellow);
        colorNameList = new ArrayList<>(colorMap.keySet());
        Collections.shuffle(colorNameList);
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
        if (currentRound >= colorNameList.size()) {
            endGame(); // All rounds finished
            return;
        }

        String currentColorName = colorNameList.get(currentRound);
        int currentColorResId = colorMap.get(currentColorName);
        objectImageView.setImageResource(currentColorResId);

        List<String> choices = new ArrayList<>();
        choices.add(currentColorName);

        while (choices.size() < 4) {
            int randomIndex = (int) (Math.random() * colorNameList.size());
            String randomColorName = colorNameList.get(randomIndex);
            if (!choices.contains(randomColorName)) {
                choices.add(randomColorName);
            }
        }

        Collections.shuffle(choices);

        choice1.setText(choices.get(0));
        choice2.setText(choices.get(1));
        choice3.setText(choices.get(2));
        choice4.setText(choices.get(3));
    }

    @Override
    public void onClick(View v) {
        totalClicks++; // --- 7. TRACK EVERY CLICK ---

        Button selectedButton = (Button) v;
        String selectedColorName = selectedButton.getText().toString();
        String correctColorName = colorNameList.get(currentRound);

        if (selectedColorName.equals(correctColorName)) {
            // --- CORRECT CLICK ---
            correctClicks++; // --- 8. TRACK CORRECT CLICK ---
            score++;
            scoreTextView.setText("Score: " + score);
            Toast.makeText(this, "Correct!", Toast.LENGTH_SHORT).show(); // Added positive feedback
        } else {
            // --- WRONG CLICK ---
            Toast.makeText(this, "Wrong!", Toast.LENGTH_SHORT).show();
        }

        // Move to next round regardless of answer
        currentRound++;
        new Handler().postDelayed(this::startNewRound, 500);
    }

    // --- 9. THIS IS THE FINAL FIX ---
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