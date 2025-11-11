package com.example.ambieye.api.model;

import com.google.gson.annotations.SerializedName;

// This matches schemas.QueryMessage
public class QueryMessageResponse {
    @SerializedName("id")
    int id;

    @SerializedName("message_text")
    String messageText;

    @SerializedName("timestamp")
    String timestamp; // The server sends this as a String (ISO 8601 date)

    @SerializedName("sender_id")
    int senderId;

    // --- ADDED GETTERS TO FIX ADAPTER ERRORS ---

    public int getId() {
        return id;
    }

    public String getMessageText() {
        return messageText;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public int getSenderId() {
        return senderId;
    }
}