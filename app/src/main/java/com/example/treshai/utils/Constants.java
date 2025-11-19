package com.example.treshai.utils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Constants {
    // Ganti dengan API key Gemini Anda
    // Dapatkan gratis di: https://aistudio.google.com/app/apikey
    public static final String GEMINI_API_KEY = "AIzaSyAOyiIc32D8tQgow9NiYTtU1VLkch5oZq4";
    
    // Base URL untuk Gemini API
    public static final String GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/";
    
    // Model yang digunakan
    public static final String GEMINI_MODEL = "gemini-2.5-flash";
    
    // Mood types
    public static final List<String> MOOD_TYPES = Arrays.asList(
        "senang", "sedih", "cemas", "stres", "marah", "bingung", "netral"
    );
    
    // Chart colors
    public static final Map<String, String> MOOD_COLORS = new HashMap<String, String>() {{
        put("senang", "#4CAF50");
        put("sedih", "#2196F3");
        put("cemas", "#FF9800");
        put("stres", "#F44336");
        put("marah", "#E91E63");
        put("bingung", "#9C27B0");
        put("netral", "#607D8B");
    }};
}