package com.example.ambieye.api.model;

// This matches the schemas.DoctorLink Pydantic model in your backend
public class DoctorLinkRequest {
    String doctor_code;

    public DoctorLinkRequest(String doctorCode) {
        this.doctor_code = doctorCode;
    }
}