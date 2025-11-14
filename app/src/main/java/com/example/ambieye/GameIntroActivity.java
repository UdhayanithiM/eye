package com.example.ambieye;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast; // Import Toast for error handling
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class GameIntroActivity extends AppCompatActivity {

    private TextView gameTitle, gameDesc, gamePoints, gameTime;
    private Button startGameBtn;
    private LinearLayout pointsLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_intro);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        gameTitle = findViewById(R.id.gameTitle);
        gameDesc = findViewById(R.id.gameDesc);
        gamePoints = findViewById(R.id.gamePoints);
        gameTime = findViewById(R.id.gameTime);
        startGameBtn = findViewById(R.id.startGameBtn);
        pointsLayout = findViewById(R.id.pointsLayout);

        Intent intent = getIntent();
        // This 'title' variable is captured by the onClickListener
        final String title = intent.getStringExtra("GAME_TITLE");
        final String desc = intent.getStringExtra("GAME_DESC");
        final String points = intent.getStringExtra("GAME_POINTS");
        final String time = intent.getStringExtra("GAME_TIME");
        final String gameType = intent.getStringExtra("GAME_TYPE");
        final String gameActivityName = intent.getStringExtra("GAME_ACTIVITY");

        gameTitle.setText(title);
        gameDesc.setText(desc);
        gamePoints.setText(points);
        gameTime.setText(time);

        if ("Movement".equals(gameType)) {
            pointsLayout.setVisibility(View.GONE);
        }

        startGameBtn.setOnClickListener(v -> {
            try {
                Class<?> gameActivityClass = Class.forName(gameActivityName);
                Intent gameIntent = new Intent(GameIntroActivity.this, gameActivityClass);

                // This is the CRITICAL line.
                // It passes the title to the game activity (which is a BaseGameActivity)
                gameIntent.putExtra("GAME_TITLE", title);

                startActivity(gameIntent);
            } catch (ClassNotFoundException e) {
                Toast.makeText(this, "Error starting game.", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            } catch (NullPointerException e) {
                Toast.makeText(this, "Error: Game activity name is missing.", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        });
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