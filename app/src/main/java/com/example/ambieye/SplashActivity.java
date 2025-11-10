package com.example.ambieye;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    // Set the splash screen delay time in milliseconds
    private static final long SPLASH_DELAY = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Use a Handler to post a delayed action
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                // --- THIS IS THE FIX ---
                // Create an Intent to start LoginActivity
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                // --- END OF FIX ---

                startActivity(intent);

                // Finish this activity so the user can't go back to it
                finish();
            }
        }, SPLASH_DELAY);
    }
}