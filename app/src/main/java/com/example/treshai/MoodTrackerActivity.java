package com.example.treshai;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.treshai.api.GeminiApiClient;
import com.example.treshai.database.AppDatabase;
import com.example.treshai.model.MoodEntry;
import com.google.android.material.card.MaterialCardView;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MoodTrackerActivity extends AppCompatActivity {
    
    private Spinner timeSpinner;
    private TextView moodSummaryText;
    private TextView dailyQuoteText;
    private MaterialCardView quoteCard;
    
    private AppDatabase database;
    private ExecutorService executorService;
    private GeminiApiClient geminiApiClient;
    
    private List<MoodEntry> allMoodEntries;
    private String[] timeRanges = {"7 Hari", "30 Hari", "90 Hari"};
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood_tracker);
        
        initializeViews();
        setupToolbar();
        setupSpinner();
        
        database = AppDatabase.getInstance(this);
        executorService = Executors.newFixedThreadPool(2);
        geminiApiClient = new GeminiApiClient();
        allMoodEntries = new ArrayList<>();
        
        loadMoodData();
        loadDailyQuote();
    }
    
    private void initializeViews() {
        timeSpinner = findViewById(R.id.timeSpinner);
        moodSummaryText = findViewById(R.id.moodSummaryText);
        dailyQuoteText = findViewById(R.id.dailyQuoteText);
        quoteCard = findViewById(R.id.quoteCard);
    }
    
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("📊 Mood Tracker");
        }
    }
    
    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_spinner_item, timeRanges);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        timeSpinner.setAdapter(adapter);
        
        timeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateMoodSummary(position);
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
    
    private void loadMoodData() {
        executorService.execute(() -> {
            List<MoodEntry> entries = database.moodEntryDao().getAllMoodEntries();
            runOnUiThread(() -> {
                allMoodEntries.clear();
                allMoodEntries.addAll(entries);
                updateMoodSummary(0); // Default to 7 days
            });
        });
    }
    
    private void updateMoodSummary(int timeRangeIndex) {
        int days;
        switch (timeRangeIndex) {
            case 1: days = 30; break;
            case 2: days = 90; break;
            default: days = 7; break;
        }
        
        long cutoffTime = System.currentTimeMillis() - (days * 24 * 60 * 60 * 1000L);
        List<MoodEntry> filteredEntries = new ArrayList<>();
        
        for (MoodEntry entry : allMoodEntries) {
            if (entry.getDate().getTime() >= cutoffTime) {
                filteredEntries.add(entry);
            }
        }
        
        updateMoodSummaryText(filteredEntries, days);
    }
    
    private void updateMoodSummaryText(List<MoodEntry> entries, int days) {
        if (entries.isEmpty()) {
            moodSummaryText.setText("📊 Tidak ada data mood dalam " + days + " hari terakhir.\n\n" +
                    "Mulai chat dengan TreshAI untuk tracking mood otomatis! 🤖\n\n" +
                    "Fitur yang tersedia:\n" +
                    "• Chat dengan AI empatik\n" +
                    "• Deteksi mood otomatis\n" +
                    "• Analytics mood harian\n" +
                    "• Kutipan motivasi");
            return;
        }
        
        Map<String, Integer> moodCounts = new HashMap<>();
        for (MoodEntry entry : entries) {
            String mood = entry.getMood();
            moodCounts.put(mood, moodCounts.getOrDefault(mood, 0) + 1);
        }
        
        StringBuilder summary = new StringBuilder();
        summary.append("📊 Analisis Mood ").append(days).append(" Hari Terakhir\n\n");
        summary.append("📝 Total tracking: ").append(entries.size()).append(" kali\n\n");
        
        summary.append("📈 Distribusi Mood:\n");
        
        // Sort moods by count (descending)
        List<Map.Entry<String, Integer>> sortedMoods = new ArrayList<>(moodCounts.entrySet());
        sortedMoods.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        
        for (Map.Entry<String, Integer> entry : sortedMoods) {
            String emoji = getMoodEmoji(entry.getKey());
            String mood = capitalizeFirst(entry.getKey());
            int count = entry.getValue();
            float percentage = (count * 100.0f) / entries.size();
            
            summary.append(emoji).append(" ").append(mood)
                   .append(": ").append(count).append(" kali (")
                   .append(String.format("%.1f", percentage)).append("%)\n");
        }
        
        // Most recent mood
        MoodEntry latestEntry = Collections.max(entries, 
                (a, b) -> Long.compare(a.getDate().getTime(), b.getDate().getTime()));
        
        summary.append("\n🎯 Mood terakhir: ").append(getMoodEmoji(latestEntry.getMood()))
               .append(" ").append(capitalizeFirst(latestEntry.getMood()));
        
        // Most common mood
        String mostCommonMood = sortedMoods.get(0).getKey();
        summary.append("\n⭐ Mood dominan: ").append(getMoodEmoji(mostCommonMood))
               .append(" ").append(capitalizeFirst(mostCommonMood));
        
        // Mood trend insight
        if (entries.size() >= 3) {
            summary.append("\n\n💡 Insight: ");
            if (mostCommonMood.equals("happy")) {
                summary.append("Anda dalam kondisi mood yang positif! Pertahankan ya! 😊");
            } else if (mostCommonMood.equals("sad") || mostCommonMood.equals("anxious")) {
                summary.append("Sepertinya Anda butuh dukungan. Chat dengan TreshAI untuk bantuan emotional support.");
            } else {
                summary.append("Mood Anda cukup bervariasi. Ini normal! Terus komunikasikan perasaan Anda.");
            }
        }
        
        moodSummaryText.setText(summary.toString());
    }
    
    private String getMoodEmoji(String mood) {
        switch (mood.toLowerCase()) {
            case "happy": case "joy": return "😊";
            case "sad": case "sadness": return "😢";
            case "angry": case "anger": return "😤";
            case "anxious": case "anxiety": return "😰";
            case "tired": case "fatigue": return "😴";
            case "confused": case "confusion": return "🤔";
            default: return "🤖";
        }
    }
    
    private void loadDailyQuote() {
        // Get current dominant mood
        String currentMood = "neutral";
        if (!allMoodEntries.isEmpty()) {
            MoodEntry latestEntry = Collections.max(allMoodEntries, 
                    (a, b) -> Long.compare(a.getDate().getTime(), b.getDate().getTime()));
            currentMood = latestEntry.getMood();
        }
        
        final String finalMood = currentMood;
        executorService.execute(() -> {
            try {
                String quote = geminiApiClient.getDailyQuote(finalMood);
                runOnUiThread(() -> {
                    dailyQuoteText.setText(quote);
                    quoteCard.setVisibility(View.VISIBLE);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    String[] defaultQuotes = {
                            "\"Setiap hari adalah kesempatan baru untuk kebahagiaan.\" - TreshAI",
                            "\"Perasaan adalah sementara, tapi kekuatan Anda permanen.\" - TreshAI",
                            "\"Berbagi perasaan adalah langkah pertama menuju penyembuhan.\" - TreshAI"
                    };
                    int randomIndex = (int) (Math.random() * defaultQuotes.length);
                    dailyQuoteText.setText(defaultQuotes[randomIndex]);
                    quoteCard.setVisibility(View.VISIBLE);
                });
            }
        });
    }
    
    private String capitalizeFirst(String text) {
        if (text == null || text.isEmpty()) return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}