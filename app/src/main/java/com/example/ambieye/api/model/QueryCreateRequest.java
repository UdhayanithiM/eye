package com.example.ambieye.api.model;

// This matches your backend schemas.QueryCreate
public class QueryCreateRequest {
    String subject;
    String urgency;
    String first_message;

    public QueryCreateRequest(String subject, String urgency, String first_message) {
        this.subject = subject;
        this.urgency = urgency;
        this.first_message = first_message;
    }
}