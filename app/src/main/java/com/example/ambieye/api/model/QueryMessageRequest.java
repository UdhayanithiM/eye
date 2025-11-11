package com.example.ambieye.api.model;

// This matches schemas.QueryMessageCreate in your backend
public class QueryMessageRequest {
    String message_text;

    public QueryMessageRequest(String message_text) {
        this.message_text = message_text;
    }
}