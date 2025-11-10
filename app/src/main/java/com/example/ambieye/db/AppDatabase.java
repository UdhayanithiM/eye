// In file: db/AppDatabase.java
package com.example.ambieye.db;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

// --- 1. CHANGE VERSION TO 2 ---
@Database(entities = {UserEntity.class, GameSessionEntity.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract UserDao userDao();
    // public abstract GameSessionDao gameSessionDao(); // We'd add this too

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "eyenova_local_db")
                            .allowMainThreadQueries()
                            // --- 2. ADD THIS LINE ---
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}