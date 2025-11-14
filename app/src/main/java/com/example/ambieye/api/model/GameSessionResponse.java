package com.example.ambieye.api.model;

import com.google.gson.annotations.SerializedName;
import java.util.Date;

/**
 * Represents a single game session returned from the backend API.
 * This matches the 'GameSession' schema in your backend's schemas.py.
 */
public class GameSessionResponse {

    @SerializedName("id")
    private int id;

    @SerializedName("patient_id")
    private int patientId;

    @SerializedName("date_played")
    // NEW
    private String datePlayed;// Gson can parse ISO date strings into Date objects

    @SerializedName("game_name")
    private String gameName;

    @SerializedName("score")
    private int score;

    @SerializedName("accuracy")
    private float accuracy;

    @SerializedName("duration_seconds")
    private int durationSeconds;

    // --- Getters ---

    public int getId() {
        return id;
    }

    public int getPatientId() {
        return patientId;
    }

    public String getDatePlayed() {
        return datePlayed;
    }

    public String getGameName() {
        return gameName;
    }

    public int getScore() {
        return score;
    }

    public float getAccuracy() {
        return accuracy;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }
}