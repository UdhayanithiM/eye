package com.example.ambieye.api.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

// This matches schemas.Query
public class QueryResponse {
    @SerializedName("id")
    int id;

    @SerializedName("subject")
    String subject;

    @SerializedName("status")
    String status; // "Pending" or "Answered"

    @SerializedName("date_created")
    String dateCreated; // ISO 8601 date string

    @SerializedName("patient_id")
    int patientId;

    @SerializedName("doctor_id")
    int doctorId;

    @SerializedName("messages")
    List<QueryMessageResponse> messages;

    // --- Getters ---
    public int getId() { return id; }
    public String getSubject() { return subject; }
    public String getStatus() { return status; }
    public String getDateCreated() { return dateCreated; }
    public int getPatientId() { return patientId; }
    public int getDoctorId() { return doctorId; }
    public List<QueryMessageResponse> getMessages() { return messages; }
}