package com.example.ambieye;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ambieye.api.model.QueryMessageResponse;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class QueryMessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_SENT = 1;
    private static final int VIEW_TYPE_RECEIVED = 2;

    private List<QueryMessageResponse> messages;
    private int currentUserServerId; // The SERVER ID of the user on this device
    private DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

    public QueryMessageAdapter(List<QueryMessageResponse> messages, int currentUserServerId) {
        this.messages = messages;
        this.currentUserServerId = currentUserServerId;
    }

    @Override
    public int getItemViewType(int position) {
        QueryMessageResponse message = messages.get(position);
        if (message.getSenderId() == currentUserServerId) {
            return VIEW_TYPE_SENT;
        } else {
            return VIEW_TYPE_RECEIVED;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_SENT) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_chat_sent, parent, false);
            return new SentMessageViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_chat_received, parent, false);
            return new ReceivedMessageViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        QueryMessageResponse message = messages.get(position);

        String formattedTime = "...";
        try {
            Instant instant = Instant.parse(message.getTimestamp());
            formattedTime = instant.atZone(ZoneId.systemDefault()).toLocalTime().format(timeFormatter);
        } catch (Exception e) {
            // Failsafe
        }

        if (holder.getItemViewType() == VIEW_TYPE_SENT) {
            ((SentMessageViewHolder) holder).bind(message, formattedTime);
        } else {
            ((ReceivedMessageViewHolder) holder).bind(message, formattedTime);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    // ViewHolder for SENT messages (Right side)
    // This one is correct and matches your item_chat_sent.xml
    private static class SentMessageViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessageText, tvTimestamp;

        SentMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessageText = itemView.findViewById(R.id.tvMessageText);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
        }

        void bind(QueryMessageResponse message, String formattedTime) {
            if (tvMessageText != null) {
                tvMessageText.setText(message.getMessageText());
            }
            if (tvTimestamp != null) {
                tvTimestamp.setText(formattedTime);
            }
        }
    }

    // --- THIS IS THE FIX ---
    // ViewHolder for RECEIVED messages (Left side)
    private static class ReceivedMessageViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessageText, tvTimestamp;

        ReceivedMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            // Use the IDs from your item_chat_received.xml
            // (which are likely messageText and timestampText)
            tvMessageText = itemView.findViewById(R.id.messageText);
            tvTimestamp = itemView.findViewById(R.id.timestampText);
        }

        void bind(QueryMessageResponse message, String formattedTime) {
            if (tvMessageText != null) {
                tvMessageText.setText(message.getMessageText());
            }
            if (tvTimestamp != null) {
                tvTimestamp.setText(formattedTime);
            }
        }
    }
    // --- END OF FIX ---
}