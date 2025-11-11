package com.example.ambieye;

public class HistoryItem {
    private String dateNumber, dateMonth, gameName, gameTime;
    private int gameScore; // <-- 1. CHANGED from String to int
    private float accuracy; // <-- 2. CHANGED from int to float

    // 3. UPDATED CONSTRUCTOR
    public HistoryItem(String dateNumber, String dateMonth, String gameName, String gameTime, int gameScore, float accuracy) {
        this.dateNumber = dateNumber;
        this.dateMonth = dateMonth;
        this.gameName = gameName;
        this.gameTime = gameTime;
        this.gameScore = gameScore;
        this.accuracy = accuracy;
    }

    public String getDateNumber() {
        return dateNumber;
    }

    public String getDateMonth() {
        return dateMonth;
    }

    public String getGameName() {
        return gameName;
    }

    public String getGameTime() {
        return gameTime;
    }

    public int getGameScore() { // <-- 4. CHANGED
        return gameScore;
    }

    public float getAccuracy() { // <-- 5. CHANGED
        return accuracy;
    }
}