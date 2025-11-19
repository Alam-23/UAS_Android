package com.example.treshai;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import android.content.SharedPreferences;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class MainActivity extends AppCompatActivity {

    private MaterialButton startChatButton;
    private MaterialCardView moodTrackerCard;
    private MaterialCardView settingsCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply saved theme preference
        SharedPreferences prefs = getSharedPreferences("TreshAI_Prefs", MODE_PRIVATE);
        boolean isDarkMode = prefs.getBoolean("dark_mode", false);
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initializeViews();
        setupClickListeners();
    }
    
    private void initializeViews() {
        startChatButton = findViewById(R.id.startChatButton);
        moodTrackerCard = findViewById(R.id.moodTrackerCard);
        settingsCard = findViewById(R.id.settingsCard);
    }
    
    private void setupClickListeners() {
        // Start chat
        startChatButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ChatActivity.class);
            startActivity(intent);
        });
        
        // Mood tracker
        moodTrackerCard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MoodTrackerActivity.class);
            startActivity(intent);
        });
        
        // Settings
        settingsCard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
        });
    }
}