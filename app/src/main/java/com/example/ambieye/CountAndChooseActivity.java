package com.example.ambieye;

import android.app.AlertDialog; // <-- 1. REMOVED THIS
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

// import androidx.appcompat.app.AppCompatActivity; // <-- 2. REMOVED THIS
import com.example.ambieye.BaseGameActivity; // <-- 3. ADDED THIS

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// --- 4. EXTEND BaseGameActivity ---
public class CountAndChooseActivity extends BaseGameActivity implements View.OnClickListener {

    private TextView scoreTextView, timerTextView;
    private GridLayout objectsGrid;
    private Button choice1, choice2, choice3, choice4;

    private int score = 0;
    private int correctCount;
    private Random random = new Random();

    private CountDownTimer timer;

    // --- 5. ADD FIELDS FOR ACCURACY ---
    private int totalClicks = 0;
    private int correctClicks = 0;
    // --- END ADD ---

    private static final int TOTAL_CELLS = 20; // 5 columns * 4 rows
    private int[] ballDrawables = {R.drawable.ball_red, R.drawable.ball_green, R.drawable.ball_blue, R.drawable.ball_yellow};


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); // --- 6. This now calls BaseGameActivity.onCreate()
        setContentView(R.layout.activity_count_and_choose);

        scoreTextView = findViewById(R.id.scoreTextView);
        timerTextView = findViewById(R.id.timerTextView);
        objectsGrid = findViewById(R.id.objectsGrid);

        choice1 = findViewById(R.id.choice1);
        choice2 = findViewById(R.id.choice2);
        choice3 = findViewById(R.id.choice3);
        choice4 = findViewById(R.id.choice4);

        choice1.setOnClickListener(this);
        choice2.setOnClickListener(this);
        choice3.setOnClickListener(this);
        choice4.setOnClickListener(this);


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
        // Your existing logic here is fine
        objectsGrid.removeAllViews();
        correctCount = random.nextInt(10) + 5; // Random count between 5 and 14
        generateObjects();

        List<Integer> choices = new ArrayList<>();
        choices.add(correctCount);

        while (choices.size() < 4) {
            int randomChoice = random.nextInt(20) + 1;
            if (randomChoice != correctCount && !choices.contains(randomChoice)) {
                choices.add(randomChoice);
            }
        }

        Collections.shuffle(choices);

        choice1.setText(String.valueOf(choices.get(0)));
        choice2.setText(String.valueOf(choices.get(1)));
        choice3.setText(String.valueOf(choices.get(2)));
        choice4.setText(String.valueOf(choices.get(3)));
    }


    private void generateObjects() {
        // Your existing generateObjects logic is correct
        List<Integer> gridItems = new ArrayList<>();
        for (int i = 0; i < correctCount; i++) {
            gridItems.add(ballDrawables[random.nextInt(ballDrawables.length)]);
        }
        int emptyCells = TOTAL_CELLS - correctCount;
        for (int i = 0; i < emptyCells; i++) {
            gridItems.add(0);
        }
        Collections.shuffle(gridItems);

        for (int drawableRes : gridItems) {
            ImageView cell = new ImageView(this);

            if (drawableRes != 0) {
                cell.setImageResource(drawableRes);
                cell.setScaleType(ImageView.ScaleType.FIT_CENTER);
                cell.setPadding(8, 8, 8, 8);
            }

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = 0;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, GridLayout.FILL, 1f);
            params.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, GridLayout.FILL, 1f);
            params.setMargins(4, 4, 4, 4);
            cell.setLayoutParams(params);
            objectsGrid.addView(cell);
        }
    }

    @Override
    public void onClick(View v) {
        totalClicks++; // --- 7. TRACK EVERY CLICK ---

        Button selectedButton = (Button) v;
        int selectedCount = Integer.parseInt(selectedButton.getText().toString());

        if (selectedCount == correctCount) {
            // --- CORRECT CLICK ---
            correctClicks++; // --- 8. TRACK CORRECT CLICK ---
            score++;
            scoreTextView.setText("Score: " + score);
            Toast.makeText(this, "Correct!", Toast.LENGTH_SHORT).show();
        } else {
            // --- WRONG CLICK ---
            Toast.makeText(this, "Wrong!", Toast.LENGTH_SHORT).show();
        }
        startNewRound();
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
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }
    }
}