package com.example.treshai.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.Date;

@Entity(tableName = "mood_entries")
public class MoodEntry {
    @PrimaryKey(autoGenerate = true)
    private long id = 0;
    
    private String mood; // senang, sedih, cemas, stres, marah, bingung, netral
    private Date date;
    private int intensity = 5; // 1-10 scale
    
    // Constructors
    public MoodEntry() {}
    
    public MoodEntry(String mood, Date date) {
        this.mood = mood;
        this.date = date;
    }
    
    public MoodEntry(String mood, Date date, int intensity) {
        this.mood = mood;
        this.date = date;
        this.intensity = intensity;
    }
    
    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    
    public String getMood() { return mood; }
    public void setMood(String mood) { this.mood = mood; }
    
    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
    
    public int getIntensity() { return intensity; }
    public void setIntensity(int intensity) { this.intensity = intensity; }
}