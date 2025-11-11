package com.example.ambieye.api.model;

import com.google.gson.annotations.SerializedName;

/**
 * This class represents the JSON data sent TO the backend
 * when creating a new game session.
 * This matches the 'GameSessionCreate' schema in schemas.py.
 */
public class GameSessionRequest {

    @SerializedName("game_name")
    private String gameName;

    @SerializedName("score")
    private int score;

    @SerializedName("accuracy")
    private float accuracy;

    @SerializedName("duration_seconds")
    private int durationSeconds;

    // Constructor
    public GameSessionRequest(String gameName, int score, float accuracy, int durationSeconds) {
        this.gameName = gameName;
        this.score = score;
        this.accuracy = accuracy;
        this.durationSeconds = durationSeconds;
    }
}