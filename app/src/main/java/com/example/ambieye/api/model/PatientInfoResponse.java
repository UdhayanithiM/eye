package com.example.ambieye.api.model;

import com.google.gson.annotations.SerializedName;

// This matches schemas.PatientInfo from your backend
public class PatientInfoResponse {

    @SerializedName("id")
    int id;

    @SerializedName("email")
    String email;

    @SerializedName("full_name")
    String fullName;

    @SerializedName("age")
    Integer age;

    @SerializedName("gender")
    String gender;

    // --- Getters ---
    public int getId() { return id; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public Integer getAge() { return age; }
    public String getGender() { return gender; }
}