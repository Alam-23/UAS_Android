package com.example.treshai;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import com.example.treshai.database.AppDatabase;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SettingsActivity extends AppCompatActivity {
    
    private SwitchMaterial darkModeSwitch;
    private SwitchMaterial notificationSwitch;
    private MaterialCardView clearDataCard;
    private MaterialCardView exportDataCard;
    private MaterialCardView aboutCard;
    private MaterialCardView privacyCard;
    
    private SharedPreferences sharedPreferences;
    private AppDatabase database;
    private ExecutorService executorService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        
        initializeViews();
        setupToolbar();
        
                sharedPreferences = getSharedPreferences("TreshAI_Prefs", MODE_PRIVATE);
        database = AppDatabase.getInstance(this);
        executorService = Executors.newSingleThreadExecutor();
        
        setupPreferences();
        setupClickListeners();
    }
    
    private void initializeViews() {
        darkModeSwitch = findViewById(R.id.darkModeSwitch);
        notificationSwitch = findViewById(R.id.notificationSwitch);
        clearDataCard = findViewById(R.id.clearDataCard);
        exportDataCard = findViewById(R.id.exportDataCard);
        aboutCard = findViewById(R.id.aboutCard);
        privacyCard = findViewById(R.id.privacyCard);
    }
    
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("⚙️ Pengaturan");
        }
    }
    
    private void setupPreferences() {
        // Dark mode preference
        boolean isDarkMode = sharedPreferences.getBoolean("dark_mode", false);
        darkModeSwitch.setChecked(isDarkMode);
        
        // Notification preference
        boolean isNotificationEnabled = sharedPreferences.getBoolean("notifications", true);
        notificationSwitch.setChecked(isNotificationEnabled);
    }
    
    private void setupClickListeners() {
        // Dark mode toggle
        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sharedPreferences.edit().putBoolean("dark_mode", isChecked).apply();
            
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
            
            // Recreate activity to apply theme
            recreate();
        });
        
        // Notification toggle
        notificationSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sharedPreferences.edit().putBoolean("notifications", isChecked).apply();
            
            String message = isChecked ? "Notifikasi diaktifkan" : "Notifikasi dinonaktifkan";
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        });
        
        // Clear data
        clearDataCard.setOnClickListener(v -> showClearDataDialog());
        
        // Export data
        exportDataCard.setOnClickListener(v -> exportData());
        
        // About
        aboutCard.setOnClickListener(v -> showAboutDialog());
        
        // Privacy policy
        privacyCard.setOnClickListener(v -> showPrivacyPolicy());
    }
    
    private void showClearDataDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Semua Data")
                .setMessage("Apakah Anda yakin ingin menghapus semua data chat dan mood tracking? " +
                           "Tindakan ini tidak dapat dibatalkan.")
                .setIcon(R.drawable.ic_warning)
                .setPositiveButton("Hapus", (dialog, which) -> clearAllData())
                .setNegativeButton("Batal", null)
                .show();
    }
    
    private void clearAllData() {
        executorService.execute(() -> {
            try {
                // Clear database
                database.chatMessageDao().clearAllMessages();
                database.moodEntryDao().clearAllMoodEntries();
                
                // Clear shared preferences (except settings)
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.remove("last_quote_date");
                editor.apply();
                
                runOnUiThread(() -> {
                    Toast.makeText(this, "Semua data berhasil dihapus", Toast.LENGTH_LONG).show();
                });
                
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Gagal menghapus data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    private void exportData() {
        executorService.execute(() -> {
            try {
                // Get data counts
                int chatCount = database.chatMessageDao().getMessageCount();
                int moodCount = database.moodEntryDao().getMoodEntryCount();
                
                runOnUiThread(() -> {
                    String message = String.format(
                            "Data Anda:\n\n" +
                            "💬 Pesan chat: %d\n" +
                            "😊 Mood entries: %d\n\n" +
                            "Fitur export akan segera tersedia di update mendatang.",
                            chatCount, moodCount);
                    
                    new AlertDialog.Builder(this)
                            .setTitle("Export Data")
                            .setMessage(message)
                            .setPositiveButton("OK", null)
                            .show();
                });
                
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Gagal membaca data", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
    
    private void showAboutDialog() {
        String aboutText = "🤖 TreshAI v1.0\n\n" +
                "AI Emotional Chat + Mood Tracking\n\n" +
                "Fitur:\n" +
                "• Chat dengan AI empatik\n" +
                "• Analisis mood otomatis\n" +
                "• Tracking mood harian\n" +
                "• Grafik mood mingguan\n" +
                "• Kutipan motivasi harian\n" +
                "• Data tersimpan lokal\n\n" +
                "Powered by Google Gemini AI\n\n" +
                "Dibuat dengan ❤️ untuk kesehatan mental yang lebih baik.";
        
        new AlertDialog.Builder(this)
                .setTitle("Tentang TreshAI")
                .setMessage(aboutText)
                .setIcon(R.mipmap.ic_launcher)
                .setPositiveButton("OK", null)
                .setNeutralButton("Rate App", (dialog, which) -> {
                    // In real app, this would open Play Store
                    Toast.makeText(this, "Terima kasih! Fitur rate akan tersedia di Play Store", 
                            Toast.LENGTH_SHORT).show();
                })
                .show();
    }
    
    private void showPrivacyPolicy() {
        String privacyText = "🔒 Kebijakan Privasi TreshAI\n\n" +
                "Keamanan Data:\n" +
                "• Semua data tersimpan lokal di perangkat Anda\n" +
                "• Tidak ada data yang dikirim ke server kami\n" +
                "• Komunikasi dengan Google Gemini AI menggunakan HTTPS\n\n" +
                "Data yang Dikumpulkan:\n" +
                "• Pesan chat untuk respons AI\n" +
                "• Mood analysis untuk tracking\n" +
                "• Timestamp untuk grafik\n\n" +
                "Penggunaan Data:\n" +
                "• Hanya untuk memberikan layanan AI chat\n" +
                "• Analisis mood untuk insight personal\n" +
                "• Tidak dibagikan dengan pihak ketiga\n\n" +
                "Anda dapat menghapus semua data kapan saja melalui pengaturan.";
        
        new AlertDialog.Builder(this)
                .setTitle("Kebijakan Privasi")
                .setMessage(privacyText)
                .setPositiveButton("Mengerti", null)
                .show();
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