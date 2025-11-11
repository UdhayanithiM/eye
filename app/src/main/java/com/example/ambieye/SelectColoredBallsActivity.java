package com.example.ambieye;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.MenuItem;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast; // <-- 1. ADD THIS IMPORT

// import androidx.appcompat.app.AppCompatActivity; // <-- 2. REMOVE THIS
import com.example.ambieye.BaseGameActivity; // <-- 3. ADD THIS IMPORT
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// --- 4. EXTEND BaseGameActivity ---
public class SelectColoredBallsActivity extends BaseGameActivity {

    private TextView scoreTextView, timerTextView, instructionTextView;
    private GridLayout ballsGrid;

    private int score = 0;
    private int currentRound = 0;
    private String[] colorsToFind = {"Red", "Green", "Blue", "Black"};
    private int[] colorResources = {R.drawable.ball_red, R.drawable.ball_green, R.drawable.ball_blue, R.drawable.ball_black};
    private int correctColor;

    private CountDownTimer timer;

    // --- 5. ADD FIELDS FOR ACCURACY ---
    private int totalClicks = 0;
    private int correctClicks = 0;
    // --- END ADD ---

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); // --- 6. This now calls BaseGameActivity.onCreate()
        setContentView(R.layout.activity_select_colored_balls);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        scoreTextView = findViewById(R.id.scoreTextView);
        timerTextView = findViewById(R.id.timerTextView);
        instructionTextView = findViewById(R.id.instructionTextView);
        ballsGrid = findViewById(R.id.ballsGrid);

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
        if (currentRound >= colorsToFind.length) {
            endGame(); // All rounds finished
            return;
        }

        String colorToFind = colorsToFind[currentRound];
        correctColor = colorResources[currentRound];
        instructionTextView.setText("Select the " + colorToFind + " Balls");

        ballsGrid.removeAllViews();
        generateBalls();
    }

    private void generateBalls() {
        // Your existing generateBalls logic is correct for alignment.
        List<Integer> balls = new ArrayList<>();
        for (int i = 0; i < 5; i++) { // Add 5 correct balls
            balls.add(correctColor);
        }
        for (int i = 0; i < 15; i++) { // Add 15 random incorrect balls
            int randomColor;
            do {
                randomColor = colorResources[(int) (Math.random() * colorResources.length)];
            } while (randomColor == correctColor);
            balls.add(randomColor);
        }
        Collections.shuffle(balls);
        for (int i = 0; i < balls.size(); i++) {
            int ballColor = balls.get(i);
            ImageView ball = new ImageView(this);
            ball.setImageResource(ballColor);
            ball.setOnClickListener(this::onBallClicked);
            ball.setPadding(8, 8, 8, 8);
            int row = i / ballsGrid.getColumnCount();
            int col = i % ballsGrid.getColumnCount();
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = 0;
            params.columnSpec = GridLayout.spec(col, 1f);
            params.rowSpec = GridLayout.spec(row, 1f);
            int margin = 8;
            params.setMargins(margin, margin, margin, margin);
            ball.setLayoutParams(params);
            ballsGrid.addView(ball);
        }
    }


    public void onBallClicked(View view) {
        ImageView clickedBall = (ImageView) view;

        totalClicks++; // --- 7. TRACK EVERY CLICK ---

        // Use getDrawable().getConstantState() for reliable comparison
        if (clickedBall.getDrawable().getConstantState() == getResources().getDrawable(correctColor, getTheme()).getConstantState()) {
            // --- CORRECT CLICK ---
            correctClicks++; // --- 8. TRACK CORRECT CLICK ---
            score++;
            scoreTextView.setText("Score: " + score);
            clickedBall.setVisibility(View.INVISIBLE);
            checkIfRoundOver();
        } else {
            // --- WRONG CLICK ---
            Toast.makeText(this, "Wrong!", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkIfRoundOver() {
        boolean allFound = true;
        for (int i = 0; i < ballsGrid.getChildCount(); i++) {
            ImageView ball = (ImageView) ballsGrid.getChildAt(i);
            if (ball.getDrawable().getConstantState() == getResources().getDrawable(correctColor, getTheme()).getConstantState()
                    && ball.getVisibility() == View.VISIBLE) {
                allFound = false;
                break;
            }
        }

        if (allFound) {
            currentRound++;
            Toast.makeText(this, "Round Cleared!", Toast.LENGTH_SHORT).show();
            new Handler().postDelayed(this::startNewRound, 1000);
        }
    }

    // --- 9. THIS IS THE FINAL FIX ---
    private void endGame() {
        if (timer != null) {
            timer.cancel();
        }

        // Calculate accuracy
        float accuracy = (totalClicks == 0) ? 0 : ((float) correctClicks / totalClicks) * 100;

        // Call the method from BaseGameActivity to save and show dialog
        // This one line replaces your old AlertDialog code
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