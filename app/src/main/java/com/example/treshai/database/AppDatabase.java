package com.example.treshai.database;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import android.content.Context;

import com.example.treshai.model.ChatMessage;
import com.example.treshai.model.MoodEntry;

@Database(
    entities = {ChatMessage.class, MoodEntry.class},
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters.class)
public abstract class AppDatabase extends RoomDatabase {
    
    public abstract ChatMessageDao chatMessageDao();
    public abstract MoodEntryDao moodEntryDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        AppDatabase.class,
                        "tresh_ai_database"
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}