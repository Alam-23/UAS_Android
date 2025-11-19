package com.example.treshai;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.treshai.adapter.ChatAdapter;
import com.example.treshai.api.GeminiApiClient;
import com.example.treshai.database.AppDatabase;
import com.example.treshai.model.ChatMessage;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatActivity extends AppCompatActivity {
    private static final String TAG = "ChatActivity";
    
    private RecyclerView chatRecyclerView;
    private ChatAdapter chatAdapter;
    private TextInputEditText messageEditText;
    private FloatingActionButton sendButton;
    private CircularProgressIndicator progressBar;
    
    private List<ChatMessage> chatMessages;
    private GeminiApiClient geminiApiClient;
    private AppDatabase database;
    private ExecutorService executorService;
    private Handler typingHandler;
    private ChatMessage typingMessage;
    private boolean isTyping = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        
        initializeViews();
        setupToolbar();
        setupRecyclerView();
        setupListeners();
        
        // Initialize components
        geminiApiClient = new GeminiApiClient();
        database = AppDatabase.getInstance(this);
        executorService = Executors.newSingleThreadExecutor();
        typingHandler = new Handler(Looper.getMainLooper());
        
        // Load existing messages
        loadChatHistory();
        
        // Send welcome message if no previous messages
        if (chatMessages.isEmpty()) {
            sendWelcomeMessage();
        }
    }
    
    private void initializeViews() {
        chatRecyclerView = findViewById(R.id.recyclerViewChat);
        messageEditText = findViewById(R.id.editTextMessage);
        sendButton = findViewById(R.id.fabSend);
        progressBar = findViewById(R.id.progressBarLoading);
    }
    
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("🤖 TreshAI Chat");
        }
    }
    
    private void setupRecyclerView() {
        chatMessages = new ArrayList<>();
        chatAdapter = new ChatAdapter(chatMessages);
        
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        layoutManager.setSmoothScrollbarEnabled(true);
        
        chatRecyclerView.setLayoutManager(layoutManager);
        chatRecyclerView.setAdapter(chatAdapter);
        chatRecyclerView.setHasFixedSize(false); // Allow dynamic sizing
        chatRecyclerView.setItemAnimator(null); // Disable animations for better performance
    }
    

    
    private void setupListeners() {
        sendButton.setOnClickListener(v -> sendMessage());
        
        messageEditText.setOnEditorActionListener((v, actionId, event) -> {
            sendMessage();
            return true;
        });
    }
    
    private void loadChatHistory() {
        executorService.execute(() -> {
            List<ChatMessage> messages = database.chatMessageDao().getAllMessages();
            runOnUiThread(() -> {
                chatMessages.clear();
                chatMessages.addAll(messages);
                chatAdapter.notifyDataSetChanged();
                scrollToBottom();
            });
        });
    }
    
    private void sendWelcomeMessage() {
        String welcomeText = "Halo! Saya TreshAI, asisten AI untuk Anda. 🤖\n\n" +
                "Silakan ceritakan apa saja yang ingin Anda diskusikan. " +
                "Saya siap membantu dan memberikan saran!";
        
        ChatMessage welcomeMessage = new ChatMessage(welcomeText, false, System.currentTimeMillis(), "ai");
        addMessage(welcomeMessage);
    }
    
    private void sendMessage() {
        String messageText = messageEditText.getText().toString().trim();
        if (TextUtils.isEmpty(messageText)) return;
        
        // Disable send button
        sendButton.setEnabled(false);
        
        // Add user message
        ChatMessage userMessage = new ChatMessage(messageText, true, System.currentTimeMillis(), "user");
        addMessage(userMessage);
        
        // Clear input
        messageEditText.setText("");
        
        // Disable send button during processing
        sendButton.setEnabled(false);
        
        // Send to Gemini API
        sendToGeminiApi(messageText);
    }
    

    
    private void sendToGeminiApi(String userMessage) {
        // Start typing animation
        startTypingAnimation();
        
        executorService.execute(() -> {
            try {
                // Get AI response from Gemini
                String aiResponse = geminiApiClient.getChatResponse(userMessage);
                
                runOnUiThread(() -> {
                    stopTypingAnimation();
                    sendButton.setEnabled(true);
                    
                    // Add AI response
                    ChatMessage aiMessage = new ChatMessage(aiResponse, false, System.currentTimeMillis(), "ai");
                    addMessage(aiMessage);
                });
                
            } catch (Exception e) {
                Log.e(TAG, "Error getting AI response: " + e.getMessage());
                runOnUiThread(() -> {
                    stopTypingAnimation();
                    sendButton.setEnabled(true);
                    
                    // Show specific error message based on exception type
                    String errorMessage;
                    String toastMessage;
                    
                    if (e.getMessage() != null && e.getMessage().contains("API key")) {
                        errorMessage = "🔑 API key tidak valid. Silakan periksa konfigurasi aplikasi.";
                        toastMessage = "Error: API key tidak valid";
                    } else if (e instanceof java.net.UnknownHostException) {
                        errorMessage = "🌐 Tidak dapat terhubung ke internet. Periksa koneksi Anda dan coba lagi.";
                        toastMessage = "Tidak ada koneksi internet";
                    } else if (e instanceof java.net.SocketTimeoutException) {
                        errorMessage = "⏱️ Koneksi timeout. Server mungkin sedang sibuk, coba lagi sebentar.";
                        toastMessage = "Timeout - coba lagi";
                    } else {
                        errorMessage = "😔 Maaf, terjadi kesalahan teknis. Silakan coba lagi.\n\nDetail: " + e.getMessage();
                        toastMessage = "Error: " + e.getClass().getSimpleName();
                    }
                    
                    ChatMessage errorMsg = new ChatMessage(errorMessage, false, System.currentTimeMillis(), "ai");
                    addMessage(errorMsg);
                    
                    // Show toast for user feedback
                    Toast.makeText(ChatActivity.this, toastMessage, Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    private void addMessage(ChatMessage message) {
        chatMessages.add(message);
        chatAdapter.notifyItemInserted(chatMessages.size() - 1);
        scrollToBottom();
        
        // Save to database
        executorService.execute(() -> {
            try {
                database.chatMessageDao().insertMessage(message);
            } catch (Exception e) {
                Log.e(TAG, "Error saving message to database: " + e.getMessage());
            }
        });
    }
    

    
    private void scrollToBottom() {
        if (chatMessages.size() > 0) {
            chatRecyclerView.smoothScrollToPosition(chatMessages.size() - 1);
        }
    }
    
    private void showLoading(boolean show) {
        // Using typing animation instead of progress bar
        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }
    }
    
    private void startTypingAnimation() {
        if (isTyping) return;
        
        isTyping = true;
        typingMessage = new ChatMessage("", false, System.currentTimeMillis(), "ai");
        chatMessages.add(typingMessage);
        chatAdapter.notifyItemInserted(chatMessages.size() - 1);
        scrollToBottom();
        
        animateTyping();
    }
    
    private void animateTyping() {
        if (!isTyping) return;
        
        final String[] typingStates = {"🤖", "🤖.", "🤖..", "🤖..."};
        final int[] currentIndex = {0};
        
        Runnable typingRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isTyping || typingMessage == null) return;
                
                typingMessage.setMessage(typingStates[currentIndex[0]]);
                chatAdapter.notifyItemChanged(chatMessages.size() - 1);
                
                currentIndex[0] = (currentIndex[0] + 1) % typingStates.length;
                
                if (isTyping) {
                    typingHandler.postDelayed(this, 500);
                }
            }
        };
        
        typingHandler.post(typingRunnable);
    }
    
    private void stopTypingAnimation() {
        if (!isTyping) return;
        
        isTyping = false;
        
        if (typingMessage != null && chatMessages.contains(typingMessage)) {
            int position = chatMessages.indexOf(typingMessage);
            chatMessages.remove(typingMessage);
            chatAdapter.notifyItemRemoved(position);
            typingMessage = null;
        }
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
        
        if (typingHandler != null) {
            typingHandler.removeCallbacksAndMessages(null);
        }
    }
}