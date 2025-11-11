package com.example.ambieye;

import android.animation.ValueAnimator;
import android.app.AlertDialog; // <-- 1. REMOVED THIS
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.MenuItem;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

// import androidx.appcompat.app.AppCompatActivity; // <-- 2. REMOVED THIS
import com.example.ambieye.BaseGameActivity; // <-- 3. ADDED THIS
import androidx.appcompat.widget.Toolbar;

// --- 4. EXTEND BaseGameActivity ---
public class EyeballMovementActivity extends BaseGameActivity {

    private TextView timerTextView, scoreTextView;
    private ImageView ball;
    private FrameLayout animationCanvas;
    private CountDownTimer timer;
    private ValueAnimator animator;
    private int score = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); // --- 5. This now calls BaseGameActivity.onCreate()
        setContentView(R.layout.activity_eyeball_movement);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        timerTextView = findViewById(R.id.timerTextView);
        scoreTextView = findViewById(R.id.scoreTextView);
        ball = findViewById(R.id.ball);
        animationCanvas = findViewById(R.id.animationCanvas);

        startTimer();
        startAnimation();
    }

    private void startTimer() {
        // BaseGameActivity.startTime was set in super.onCreate()
        timer = new CountDownTimer(60000, 1000) {
            public void onTick(long millisUntilFinished) {
                timerTextView.setText("Time: " + millisUntilFinished / 1000 + "s");
                score++; // Score is based on time survived
                scoreTextView.setText("Score: " + score);
            }

            public void onFinish() {
                timerTextView.setText("Time: 0s");
                // The animator and timer will be cancelled in endGame()
                endGame();
            }
        }.start();
    }

    private void startAnimation() {
        // Your animation code is perfectly fine.
        animationCanvas.post(() -> {
            int canvasWidth = animationCanvas.getWidth();
            int canvasHeight = animationCanvas.getHeight();
            int centerX = canvasWidth / 2;
            int centerY = canvasHeight / 2;
            int radiusX = centerX - (ball.getWidth() / 2) - 20;
            int radiusY = centerY - (ball.getHeight() / 2) - 20;

            animator = ValueAnimator.ofFloat(0, (float) (2 * Math.PI));
            animator.setDuration(5000); // 5 seconds per figure-eight
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.setInterpolator(new LinearInterpolator());

            animator.addUpdateListener(animation -> {
                float angle = (float) animation.getAnimatedValue();
                float x = (float) (centerX + radiusX * Math.sin(angle)) - (ball.getWidth() / 2);
                float y = (float) (centerY + radiusY * Math.sin(2 * angle)) - (ball.getHeight() / 2);
                ball.setX(x);
                ball.setY(y);
            });
            animator.start();
        });
    }

    // --- 6. THIS IS THE FINAL FIX ---
    private void endGame() {
        if (timer != null) {
            timer.cancel();
        }
        if (animator != null) {
            animator.cancel();
        }

        // This is a passive game, so accuracy is 100%
        float accuracy = 100.0f;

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
        if (animator != null) {
            animator.cancel();
        }
    }
}