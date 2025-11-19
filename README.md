# 🤖 TreshAI - AI Emotional Chat + Mood Tracking

Aplikasi Android yang mengintegrasikan AI untuk mendeteksi mood pengguna dan memberikan tracking mood mingguan dengan quotes harian yang personal.

## ✨ Fitur Utama

### 1. 🤖 AI Emotional Chat
- Chat dengan AI yang bisa mendeteksi mood dari pesan Anda
- Respon empati yang sesuai dengan emosi pengguna
- Saran aktivitas berdasarkan mood yang terdeteksi
- UI chat modern seperti WhatsApp/Telegram

### 2. 📊 Mood Tracking Mingguan
- Grafik mood 7 hari terakhir dengan MPAndroidChart
- Ringkasan statistik mood dominan dan intensitas rata-rata
- Data mood otomatis tersimpan dari analisis chat
- Visualisasi yang menarik dan mudah dipahami

### 3. ✨ Daily Quotes
- Quotes harian yang disesuaikan dengan mood terkini
- Dihasilkan otomatis oleh AI berdasarkan kondisi emosi
- Motivasi dan inspirasi yang personal

### 4. ⚙️ Pengaturan Lengkap
- Mode gelap/terang
- Hapus riwayat chat dan data mood
- Export data (dalam pengembangan)
- Informasi cara penggunaan

## 🚀 Teknologi yang Digunakan

- **Android Studio** dengan Kotlin/Java
- **Google Gemini 1.5 Flash** untuk AI analysis
- **Room Database** untuk penyimpanan lokal
- **Retrofit** untuk API communication
- **MPAndroidChart** untuk grafik mood
- **Material Design 3** untuk UI modern
- **Coroutines** untuk async operations

## 📱 Setup dan Instalasi

### 1. Clone Repository
```bash
git clone <repository-url>
cd TreshAI
```

### 2. Setup Gemini API Key
1. Kunjungi [Google AI Studio](https://aistudio.google.com/app/apikey)
2. Buat API key gratis
3. Buka file `app/src/main/java/com/example/treshai/utils/Constants.kt`
4. Ganti `YOUR_GEMINI_API_KEY_HERE` dengan API key Anda:
```kotlin
const val GEMINI_API_KEY = "your_actual_api_key_here"
```

### 3. Build Project
1. Buka project di Android Studio
2. Sync Gradle (otomatis atau manual via `File > Sync Project with Gradle Files`)
3. Build dan jalankan di emulator atau device

### 4. Dependencies yang Dibutuhkan
Semua dependencies sudah dikonfigurasi di `build.gradle.kts`:
- Retrofit & OkHttp untuk networking
- Room untuk database
- MPAndroidChart untuk grafik
- Material Design components
- Kotlin Coroutines

## 🎯 Cara Penggunaan

### 1. Chat dengan AI
- Buka aplikasi, langsung masuk ke chat
- Ketik pesan tentang perasaan atau mood Anda
- AI akan merespon dengan empati dan memberikan saran aktivitas
- Mood otomatis terdeteksi dan disimpan

### 2. Melihat Mood Tracker
- Tap icon chart di toolbar untuk melihat mood tracking
- Lihat grafik mood 7 hari terakhir
- Baca ringkasan dan quotes harian
- Monitor perkembangan emosi Anda

### 3. Pengaturan
- Tap icon settings di toolbar
- Atur tema gelap/terang
- Hapus data jika diperlukan
- Lihat informasi aplikasi

## 🔧 Struktur Project

```
app/src/main/java/com/example/treshai/
├── activity/
│   ├── ChatActivity.kt          # Main chat interface
│   ├── MoodTrackerActivity.kt   # Mood tracking & charts
│   └── SettingsActivity.kt      # App settings
├── adapter/
│   └── ChatAdapter.kt           # RecyclerView adapter for chat
├── api/
│   ├── GeminiApiService.kt      # Retrofit API interface
│   └── GeminiApiClient.kt       # API client implementation
├── database/
│   ├── AppDatabase.kt           # Room database
│   ├── ChatMessageDao.kt        # Chat data access
│   ├── MoodEntryDao.kt          # Mood data access
│   └── Converters.kt            # Date type converters
├── model/
│   ├── ChatMessage.kt           # Chat message entity
│   ├── MoodEntry.kt             # Mood entry entity
│   ├── GeminiModels.kt          # API request/response models
│   └── MoodType.kt              # Mood type enum
└── utils/
    └── Constants.kt             # App constants & API key
```

## 🎨 UI/UX Design

### Material Design 3
- Modern card-based layout
- Adaptive colors dan themes
- Smooth animations
- Accessible components

### Chat Interface
- Bubble chat dengan distinguish user/AI messages
- Mood indicators dengan emoji
- Activity suggestions dalam kotak terpisah
- Real-time typing dan loading states

### Mood Tracker
- Line chart untuk trend visualization
- Color-coded mood types
- Weekly summary dengan insights
- Legend dan keterangan mood

## 🤖 AI Integration

### Gemini 1.5 Flash
- Optimal untuk real-time chat analysis
- Cost-effective untuk aplikasi personal
- Akurat dalam mood detection bahasa Indonesia
- Fast response time

### Mood Analysis Prompt
AI menggunakan structured prompt untuk:
- Menganalisis mood dari 7 kategori
- Memberikan respon empati yang natural
- Menyarankan aktivitas yang relevan
- Menentukan intensity level 1-10

### JSON Response Format
```json
{
  "mood": "sedih",
  "response": "Aku paham kamu sedang merasa down...",
  "suggestion": "Coba dengarkan musik yang menenangkan",
  "intensity": 6
}
```

## 📊 Database Schema

### ChatMessage Table
- id (PK, auto-increment)
- message (TEXT)
- isUser (BOOLEAN)
- timestamp (DATE)
- mood (TEXT, nullable)
- suggestion (TEXT, nullable)

### MoodEntry Table
- id (PK, auto-increment)
- mood (TEXT)
- date (DATE)
- intensity (INTEGER 1-10)

## 🔮 Future Enhancements

### Versi 1.1
- [ ] Export data ke CSV/JSON
- [ ] Backup & restore cloud
- [ ] Notification untuk mood check-in harian
- [ ] Advanced mood analytics

### Versi 1.2
- [ ] Multi-language support
- [ ] Voice chat integration
- [ ] Mood prediction menggunakan ML
- [ ] Social sharing features

### Versi 1.3
- [ ] Wearable integration
- [ ] Professional therapist connection
- [ ] Group mood tracking
- [ ] Advanced AI personalities

## 🐛 Troubleshooting

### API Key Issues
- Pastikan API key valid dan aktif
- Check quota di Google AI Studio
- Verify internet connection

### Build Errors
- Clean dan rebuild project
- Invalidate caches & restart Android Studio
- Check Gradle sync status

### Runtime Issues
- Enable internet permission
- Check Room database schema
- Verify Kotlin/Java compatibility

## 📝 License

Aplikasi ini dibuat untuk tujuan pembelajaran dan personal use. Silakan fork dan modifikasi sesuai kebutuhan.

## 👨‍💻 Contributing

Contributions welcome! Please:
1. Fork repository
2. Create feature branch
3. Commit changes
4. Push dan create PR

## 📞 Support

Jika ada pertanyaan atau bug report, silakan buat issue di repository ini.

---

**⭐ Selamat mencoba TreshAI! Semoga membantu Anda dalam memahami dan mengelola emosi dengan lebih baik.**