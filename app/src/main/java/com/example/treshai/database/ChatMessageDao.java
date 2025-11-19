package com.example.treshai.database;

import androidx.room.*;
import com.example.treshai.model.ChatMessage;
import java.util.List;

@Dao
public interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    List<ChatMessage> getAllMessages();

    @Insert
    void insertMessage(ChatMessage message);

    @Query("DELETE FROM chat_messages")
    void clearAllMessages();

    @Query("SELECT * FROM chat_messages WHERE date(timestamp/1000, 'unixepoch') = date('now') ORDER BY timestamp DESC LIMIT 1")
    ChatMessage getLastMessageToday();

    @Query("SELECT COUNT(*) FROM chat_messages")
    int getMessageCount();
}