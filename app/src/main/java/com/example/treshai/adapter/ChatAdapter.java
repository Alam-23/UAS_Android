package com.example.treshai.adapter;

import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.treshai.R;
import com.example.treshai.model.ChatMessage;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {
    
    private List<ChatMessage> chatMessages;
    private SimpleDateFormat timeFormat;
    
    public ChatAdapter(List<ChatMessage> chatMessages) {
        this.chatMessages = chatMessages;
        this.timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    }
    
    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat_message, parent, false);
        return new ChatViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage message = chatMessages.get(position);
        holder.bind(message);
    }
    
    @Override
    public int getItemCount() {
        return chatMessages.size();
    }
    
    public class ChatViewHolder extends RecyclerView.ViewHolder {
        private LinearLayout messageContainer;
        private TextView messageText;
        private TextView timeText;
        private TextView moodIndicator;
        
        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            messageContainer = itemView.findViewById(R.id.messageContainer);
            messageText = itemView.findViewById(R.id.messageText);
            timeText = itemView.findViewById(R.id.timeText);
            moodIndicator = itemView.findViewById(R.id.moodIndicator);
        }
        
        public void bind(ChatMessage message) {
            messageText.setText(message.getMessage());
            timeText.setText(timeFormat.format(new Date(message.getTimestamp())));
            
            // Hide mood indicator for cleaner look
            moodIndicator.setVisibility(View.GONE);
            
            // Set layout parameters for alignment
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) messageContainer.getLayoutParams();
            
            if (message.isFromUser()) {
                // User message - align right, take more space
                params.leftMargin = dpToPx(60);
                params.rightMargin = dpToPx(12);
                messageContainer.setBackground(createUserBubble());
                messageText.setTextColor(ContextCompat.getColor(itemView.getContext(), android.R.color.white));
                
            } else {
                // AI message - align left, take more space
                params.leftMargin = dpToPx(12);
                params.rightMargin = dpToPx(60);
                messageContainer.setBackground(createAiBubble());
                messageText.setTextColor(ContextCompat.getColor(itemView.getContext(), android.R.color.black));
            }
            
            messageContainer.setLayoutParams(params);
        }
        
        private GradientDrawable createUserBubble() {
            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.RECTANGLE);
            drawable.setColor(ContextCompat.getColor(itemView.getContext(), R.color.primary));
            
            // Rounded corners with tail effect on right
            drawable.setCornerRadii(new float[]{
                    dpToPx(16), dpToPx(16),  // top left
                    dpToPx(16), dpToPx(16),  // top right
                    dpToPx(4), dpToPx(4),    // bottom right (tail)
                    dpToPx(16), dpToPx(16)   // bottom left
            });
            
            return drawable;
        }
        
        private GradientDrawable createAiBubble() {
            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.RECTANGLE);
            
            // Light gray color for AI messages
            drawable.setColor(ContextCompat.getColor(itemView.getContext(), R.color.surface_variant));
            
            // Rounded corners with tail effect on left
            drawable.setCornerRadii(new float[]{
                    dpToPx(16), dpToPx(16),  // top left
                    dpToPx(16), dpToPx(16),  // top right
                    dpToPx(16), dpToPx(16),  // bottom right
                    dpToPx(4), dpToPx(4)     // bottom left (tail)
            });
            
            // Add subtle border for definition
            drawable.setStroke(dpToPx(1), ContextCompat.getColor(itemView.getContext(), R.color.text_secondary));
            
            return drawable;
        }

        
        private int dpToPx(float dp) {
            return Math.round(dp * itemView.getContext().getResources().getDisplayMetrics().density);
        }
    }
}