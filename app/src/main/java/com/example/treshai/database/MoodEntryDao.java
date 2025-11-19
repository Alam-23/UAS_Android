package com.example.treshai.database;

import androidx.room.*;
import com.example.treshai.model.MoodEntry;
import java.util.Date;
import java.util.List;

@Dao
public interface MoodEntryDao {
    @Query("SELECT * FROM mood_entries ORDER BY date DESC")
    List<MoodEntry> getAllMoodEntries();

    @Query("SELECT * FROM mood_entries WHERE date >= :startDate ORDER BY date ASC")
    List<MoodEntry> getMoodEntriesFromDate(Date startDate);

    @Query("SELECT * FROM mood_entries WHERE date(date/1000, 'unixepoch') >= date('now', '-7 days') ORDER BY date ASC")
    List<MoodEntry> getWeeklyMoodEntries();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertMoodEntry(MoodEntry moodEntry);

    @Query("SELECT * FROM mood_entries WHERE date(date/1000, 'unixepoch') = date('now') LIMIT 1")
    MoodEntry getTodayMoodEntry();

    @Query("DELETE FROM mood_entries")
    void clearAllMoodEntries();

    @Query("SELECT COUNT(*) FROM mood_entries")
    int getMoodEntryCount();
}