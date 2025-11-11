package com.example.ambieye;

import android.app.AlertDialog; // <-- 1. REMOVED THIS (no longer needed)
import android.os.Bundle;
import android.os.Handler;
import android.view.MenuItem;
import android.view.View;
import android.widget.GridLayout;
import androidx.appcompat.widget.AppCompatImageView;
import android.widget.TextView;
import android.widget.Toast;

// import androidx.appcompat.app.AppCompatActivity; // <-- 2. REMOVED THIS
import com.example.ambieye.BaseGameActivity; // <-- 3. ADDED THIS
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// --- 4. EXTEND BaseGameActivity ---
public class IdentifySymbolActivity extends BaseGameActivity {

    private GridLayout gridSymbols;
    private TextView tvScore, tvRound, tvTask;
    private AppCompatImageView targetSymbol;
    private int score = 0, round = 1;
    private final int totalRounds = 10;
    private int targetSymbolRes;
    private int correctSymbolsInGrid = 0;
    private Random random = new Random();

    // --- 5. ADDED FIELDS FOR ACCURACY ---
    private int totalClicks = 0;
    private int correctClicks = 0;
    // --- END ADD ---

    private int[] symbolIcons = {
            R.drawable.ic_music_note,
            R.drawable.ic_heart,
            R.drawable.ic_star,
            R.drawable.ic_square,
            R.drawable.ic_circle,
            R.drawable.ic_bell,
            R.drawable.ic_plus,
            R.drawable.ic_minus,
            R.drawable.ic_diamond,
            R.drawable.ic_question
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); // --- 6. This now calls BaseGameActivity.onCreate()
        setContentView(R.layout.activity_identify_symbol);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Identify the Symbol");
        }

        gridSymbols = findViewById(R.id.gridSymbols);
        tvScore = findViewById(R.id.tvScore);
        tvRound = findViewById(R.id.tvRound);
        tvTask = findViewById(R.id.tvTask);
        targetSymbol = findViewById(R.id.targetSymbol);

        loadNewRound();
    }

    private void loadNewRound() {
        if (round > totalRounds) {
            // --- 7. THIS IS THE FIX ---
            // Game is over. Calculate accuracy and call the base method.
            float accuracy = (totalClicks == 0) ? 0 : ((float) correctClicks / totalClicks) * 100;

            // This one line saves the game AND shows the dialog
            showEndGameDialog(score, accuracy);
            // --- END OF FIX ---
            return;
        }

        gridSymbols.removeAllViews();
        correctSymbolsInGrid = 0;

        // (Rest of your loadNewRound logic is perfectly fine)
        int randomIndex = random.nextInt(symbolIcons.length);
        targetSymbolRes = symbolIcons[randomIndex];

        tvTask.setText("Find all " + getSymbolName(targetSymbolRes) + " symbols");
        tvRound.setText("Round: " + round + "/" + totalRounds);
        targetSymbol.setImageResource(targetSymbolRes);

        List<Integer> gridItems = new ArrayList<>();
        int correctCount = random.nextInt(3) + 3; // 3 to 5 correct symbols
        for (int i = 0; i < correctCount; i++) {
            gridItems.add(targetSymbolRes);
        }
        correctSymbolsInGrid = correctCount;

        List<Integer> distractors = new ArrayList<>();
        for (int icon : symbolIcons) {
            if (icon != targetSymbolRes) {
                distractors.add(icon);
            }
        }

        for (int i = correctCount; i < 25; i++) {
            gridItems.add(distractors.get(random.nextInt(distractors.size())));
        }

        Collections.shuffle(gridItems);

        for (final int res : gridItems) {
            AppCompatImageView icon = new AppCompatImageView(this);
            icon.setImageResource(res);
            icon.setTag(res);
            icon.setPadding(12, 12, 12, 12);
            icon.setBackgroundResource(R.drawable.circle_background);
            icon.setImageTintList(ContextCompat.getColorStateList(this, R.color.brand_primary));

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = 0;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f);
            params.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f);
            params.setMargins(8, 8, 8, 8);
            icon.setLayoutParams(params);

            icon.setOnClickListener(this::checkSymbol);
            gridSymbols.addView(icon);
        }
    }

    private void checkSymbol(View v) {
        AppCompatImageView icon = (AppCompatImageView) v;
        int clickedRes = (int) icon.getTag();

        totalClicks++; // --- 8. TRACK EVERY CLICK ---

        if (clickedRes == targetSymbolRes) {
            // --- CORRECT CLICK ---
            correctClicks++; // --- 9. TRACK CORRECT CLICK ---
            score += 10;
            icon.setAlpha(0.3f);
            icon.setOnClickListener(null);
            correctSymbolsInGrid--;

            if (correctSymbolsInGrid == 0) {
                round++;
                Toast.makeText(this, "Round Cleared!", Toast.LENGTH_SHORT).show();
                new Handler().postDelayed(this::loadNewRound, 1000);
            }
        } else {
            // --- WRONG CLICK ---
            score -= 5;
            Toast.makeText(this, "Wrong!", Toast.LENGTH_SHORT).show();
        }
        tvScore.setText("Score: " + score);
    }

    // --- 10. REMOVED YOUR OLD showGameOverDialog ---
    // The BaseGameActivity.showEndGameDialog() is now used.

    // (Your getSymbolName method is perfectly fine)
    private String getSymbolName(int resId) {
        if (resId == R.drawable.ic_music_note) return "music";
        if (resId == R.drawable.ic_heart) return "heart";
        if (resId == R.drawable.ic_star) return "star";
        if (resId == R.drawable.ic_bell) return "bell";
        if (resId == R.drawable.ic_circle) return "circle";
        if (resId == R.drawable.ic_diamond) return "diamond";
        if (resId == R.drawable.ic_plus) return "plus";
        if (resId == R.drawable.ic_minus) return "minus";
        if (resId == R.drawable.ic_square) return "square";
        if (resId == R.drawable.ic_question) return "question";
        return "random";
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}