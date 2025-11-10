// In file: db/GameSessionEntity.java
package com.example.ambieye.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "game_sessions")
public class GameSessionEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int patientId; // The local DB ID of the patient

    public String gameName;
    public int score;
    public float accuracy;
    public int durationSeconds;
    public long datePlayed; // Store date as a long (timestamp)

    public boolean isSynced;
}