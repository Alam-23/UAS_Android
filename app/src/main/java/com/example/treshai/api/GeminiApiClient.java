package com.example.treshai.api;

import android.util.Log;
import com.example.treshai.utils.Constants;
import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.java.GenerativeModelFutures;
import com.google.ai.client.generativeai.type.Content;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class GeminiApiClient {
    private static final String TAG = "GeminiApiClient";
    private static final String MODEL_NAME = "gemini-2.5-flash";
    
    private final GenerativeModelFutures model;
    
    public GeminiApiClient() {
        // Initialize Gemini model with API key
        Log.d(TAG, "Initializing Gemini model: " + MODEL_NAME);
        GenerativeModel gm = new GenerativeModel(MODEL_NAME, Constants.GEMINI_API_KEY);
        this.model = GenerativeModelFutures.from(gm);
        Log.d(TAG, "Gemini model initialized successfully");
    }
    
    public String getChatResponse(String userMessage) throws Exception {
        // Validate API key
        if (Constants.GEMINI_API_KEY == null || Constants.GEMINI_API_KEY.isEmpty() || 
            Constants.GEMINI_API_KEY.equals("YOUR_API_KEY_HERE")) {
            throw new Exception("API key tidak valid. Silakan periksa Constants.GEMINI_API_KEY");
        }
        
        // Validate input
        if (userMessage == null || userMessage.trim().isEmpty()) {
            throw new IllegalArgumentException("Pesan tidak boleh kosong");
        }
        
        // Check if message is mood-related
        if (!isMoodRelatedMessage(userMessage)) {
            return "Maaf, saya hanya membantu mendeteksi mood dan memberikan dukungan emosional. 😊\n\n" +
                   "Silakan ceritakan perasaan atau mood Anda saat ini, seperti:\n" +
                   "• \"Aku sedang merasa sedih...\"\n" +
                   "• \"Hari ini aku stress banget\"\n" +
                   "• \"Lagi galau nih...\"\n" +
                   "• \"Perasaan campur aduk\"\n\n" +
                   "Saya siap mendengarkan curhatan Anda! 💝";
        }
        
        String systemPrompt = createMoodTrackingPrompt(userMessage);
        
        Log.d(TAG, "Sending request to Gemini API using model: " + MODEL_NAME);
        
        try {
            // Generate content using the SDK
            Content content = new Content.Builder()
                    .addText(systemPrompt)
                    .build();
            
            ListenableFuture<GenerateContentResponse> response = model.generateContent(content);
            GenerateContentResponse result = response.get(30, TimeUnit.SECONDS);
            
            String responseText = result.getText();
            Log.d(TAG, "API call successful with SDK");
            
            if (responseText == null || responseText.trim().isEmpty()) {
                throw new Exception("Response kosong dari Gemini API");
            }
            
            return responseText;
            
        } catch (Exception e) {
            Log.e(TAG, "Error with Gemini SDK: " + e.getMessage());
            if (e.getMessage() != null && e.getMessage().contains("404")) {
                throw new Exception("Model tidak ditemukan. Coba restart aplikasi atau periksa koneksi internet.");
            } else if (e.getMessage() != null && e.getMessage().contains("API key")) {
                throw new Exception("API key tidak valid. Silakan periksa pengaturan.");
            } else {
                throw new Exception("Gagal mendapatkan response dari AI: " + e.getMessage());
            }
        }
    }
    
    public String getDailyQuote(String currentMood) {
        try {
            String quotePrompt = "Berikan 1 kutipan motivasi singkat dalam bahasa Indonesia yang sesuai " +
                    "untuk seseorang yang sedang merasa " + currentMood + ". " +
                    "Kutipan harus positif, memberi semangat, dan maksimal 2 kalimat. " +
                    "Format: \"Kutipan\" - Penulis (jika ada)";
            
            Content content = new Content.Builder()
                    .addText(quotePrompt)
                    .build();
            
            ListenableFuture<GenerateContentResponse> response = model.generateContent(content);
            GenerateContentResponse result = response.get(15, TimeUnit.SECONDS);
            
            String responseText = result.getText();
            if (responseText != null && !responseText.trim().isEmpty()) {
                return responseText;
            }
            
        } catch (Exception e) {
            Log.w(TAG, "Quote generation error", e);
        }
        
        // Fallback quote based on mood
        return getMoodBasedQuote(currentMood);
    }
    
    private String getMoodBasedQuote(String mood) {
        switch (mood.toLowerCase()) {
            case "sedih":
                return "\"Tidak apa-apa merasa sedih. Itu menunjukkan bahwa kamu manusia yang memiliki hati.\" - Anonim";
            case "cemas":
                return "\"Kecemasan adalah seperti kursi goyang. Memberi aktivitas tapi tidak membawa kemana-mana.\" - Anonim";
            case "marah":
                return "\"Kemarahan adalah asam yang lebih merusak wadahnya daripada apapun yang dituangkannya.\" - Mark Twain";
            case "lelah":
                return "\"Istirahat ketika lelah, bukan menyerah ketika gagal.\" - Anonim";
            case "bingung":
                return "\"Dalam kebingungan, ada kesempatan untuk menemukan clarity yang baru.\" - Anonim";
            case "bahagia":
                return "\"Berbagi kebahagiaan dengan orang lain akan membuatnya berlipat ganda.\" - Anonim";
            default:
                return getDefaultQuote();
        }
    }
    
    private String createMoodTrackingPrompt(String userMessage) {
        return "Anda adalah TreshAI, asisten AI khusus untuk kesehatan mental dan dukungan emosional. " +
                "ATURAN PENTING: \n" +
                "- HANYA tanggapi pesan yang berkaitan dengan perasaan, emosi, mood, atau curhatan hati\n" +
                "- JIKA pesan bukan tentang perasaan/emosi, jawab: 'Maaf, saya hanya membantu mendeteksi mood dan memberikan dukungan emosional. Silakan ceritakan perasaan atau mood Anda saat ini.'\n" +
                "- JANGAN jawab pertanyaan umum, fakta, matematika, atau topik lain\n\n" +
                "Untuk pesan yang valid tentang mood/perasaan:\n" +
                "1. ANALISIS MOOD: Identifikasi mood/emosi user (bahagia, sedih, cemas, marah, lelah, bingung, netral)\n" +
                "2. RESPONS EMPATI: Berikan dukungan emosional yang sesuai\n" +
                "3. SARAN AKTIVITAS: Rekomendasikan 2-3 aktivitas konkret\n" +
                "4. MOTIVASI: Berikan quote penyemangat\n\n" +
                "FORMAT RESPONS untuk curhatan/mood:\n" +
                "🎭 Mood terdeteksi: [mood]\n" +
                "💬 [Respons empati personal]\n" +
                "🎯 Saran aktivitas:\n" +
                "• [Aktivitas 1]\n" +
                "• [Aktivitas 2]\n" +
                "• [Aktivitas 3]\n" +
                "✨ [Quote motivasi]\n\n" +
                "Gunakan bahasa Indonesia yang hangat dan personal. Batasi maksimal 3 paragraf.\n\n" +
                "Pesan pengguna: \"" + userMessage + "\"";
    }
    
    public boolean isMoodRelatedMessage(String userMessage) {
        String message = userMessage.toLowerCase().trim();
        
        // Keywords yang menunjukkan ini adalah curhatan/mood
        String[] moodKeywords = {
            "sedih", "senang", "bahagia", "marah", "kesal", "cemas", "khawatir", 
            "takut", "lelah", "capek", "bingung", "galau", "stress", "depresi",
            "kecewa", "menyesal", "bangga", "excited", "nervous", "panik",
            "merasa", "perasaan", "hati", "mood", "emosi", "down", "bad mood",
            "happy", "sad", "angry", "worried", "tired", "confused", "upset",
            "aku lagi", "hari ini aku", "perasaanku", "hatiku", "curhat"
        };
        
        // Cek apakah ada keyword mood dalam pesan
        for (String keyword : moodKeywords) {
            if (message.contains(keyword)) {
                return true;
            }
        }
        
        // Cek pola kalimat curhat
        if (message.matches(".*(aku|saya|gue).*(merasa|lagi|sedang).*") || 
            message.matches(".*(kenapa|mengapa).*(aku|saya|gue).*") ||
            message.matches(".*(gimana|bagaimana).*(caranya|cara).*")) {
            return true;
        }
        
        return false;
    }
    
    public String getMoodFromMessage(String userMessage) {
        try {
            String moodPrompt = "Analisis mood/emosi dari pesan berikut dan kembalikan HANYA SATU kata dalam bahasa Indonesia: " +
                    "bahagia, sedih, cemas, marah, lelah, bingung, atau netral.\n\n" +
                    "Pesan: \"" + userMessage + "\"\n\n" +
                    "Jawab hanya dengan satu kata mood:";
            
            Content content = new Content.Builder()
                    .addText(moodPrompt)
                    .build();
            
            ListenableFuture<GenerateContentResponse> response = model.generateContent(content);
            GenerateContentResponse result = response.get(10, TimeUnit.SECONDS);
            
            String moodResponse = result.getText();
            if (moodResponse != null && !moodResponse.trim().isEmpty()) {
                String mood = moodResponse.toLowerCase().trim();
                // Validate mood response
                String[] validMoods = {"bahagia", "sedih", "cemas", "marah", "lelah", "bingung", "netral"};
                for (String validMood : validMoods) {
                    if (mood.contains(validMood)) {
                        return validMood;
                    }
                }
            }
            
        } catch (Exception e) {
            Log.w(TAG, "Mood detection error", e);
        }
        
        return "netral";
    }
    
    public String getActivitySuggestions(String mood) {
        switch (mood.toLowerCase()) {
            case "sedih":
                return "• Dengarkan musik favorit yang menenangkan\n" +
                       "• Tulis jurnal tentang perasaan Anda\n" +
                       "• Hubungi teman atau keluarga yang supportif";
            
            case "cemas":
                return "• Lakukan breathing exercise (4-7-8 technique)\n" +
                       "• Coba meditasi 5-10 menit\n" +
                       "• Jalan santai di taman atau area hijau";
            
            case "marah":
                return "• Olahraga ringan seperti jogging atau push-up\n" +
                       "• Tulis di kertas apa yang membuat marah, lalu sobek\n" +
                       "• Dengarkan musik energik atau berteriak di tempat sepi";
            
            case "lelah":
                return "• Istirahat sejenak dengan power nap 15-20 menit\n" +
                       "• Minum air putih dan makan snack sehat\n" +
                       "• Stretch atau yoga ringan untuk relaksasi";
            
            case "bingung":
                return "• Buat list pro-cons untuk keputusan yang sulit\n" +
                       "• Diskusi dengan orang yang dipercaya\n" +
                       "• Ambil waktu break untuk clear mind dulu";
            
            case "bahagia":
                return "• Bagikan kebahagiaan dengan orang terdekat\n" +
                       "• Lakukan aktivitas kreatif yang disukai\n" +
                       "• Dokumentasikan momen bahagia ini";
            
            default:
                return "• Lakukan aktivitas yang Anda nikmati\n" +
                       "• Spend time dengan orang-orang tersayang\n" +
                       "• Praktikkan self-care routine harian";
        }
    }
    
    private String getDefaultQuote() {
        String[] defaultQuotes = {
                "\"Setiap hari adalah kesempatan baru untuk menjadi lebih baik.\" - Anonim",
                "\"Kekuatan tidak datang dari kemampuan fisik, tetapi dari kemauan yang tak tergoyahkan.\" - Mahatma Gandhi",
                "\"Hidup itu seperti naik sepeda. Untuk menjaga keseimbangan, kamu harus terus bergerak.\" - Albert Einstein",
                "\"Jangan tunggu momen yang tepat, ambil momen itu dan buat ia tepat.\" - Anonim",
                "\"Kebahagiaan bukanlah sesuatu yang sudah jadi. Ia datang dari tindakan kita sendiri.\" - Dalai Lama"
        };
        
        int randomIndex = (int) (Math.random() * defaultQuotes.length);
        return defaultQuotes[randomIndex];
    }
}