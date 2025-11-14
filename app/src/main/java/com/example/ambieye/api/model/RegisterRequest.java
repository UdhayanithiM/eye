package com.example.ambieye.api.model;

public class RegisterRequest {
    String email;
    String full_name;
    String password;
    String role;

    // --- ADDED ALL MISSING FIELDS ---
    String dob;
    String gender;
    String fatherName;
    String motherName;
    String address;
    String securityQuestion1;
    String securityAnswer1;
    String securityQuestion2;
    String securityAnswer2;
    // --- END ---


    public RegisterRequest(String email, String fullName, String password, String role,
                           String dob, String gender, String fatherName, String motherName,
                           String address, String securityQuestion1, String securityAnswer1,
                           String securityQuestion2, String securityAnswer2) {

        this.email = email;
        this.full_name = fullName;
        this.password = password;
        this.role = role;

        // --- ADDED ---
        this.dob = dob;
        this.gender = gender;
        this.fatherName = fatherName;
        this.motherName = motherName;
        this.address = address;
        this.securityQuestion1 = securityQuestion1;
        this.securityAnswer1 = securityAnswer1;
        this.securityQuestion2 = securityQuestion2;
        this.securityAnswer2 = securityAnswer2;
        // --- END ---
    }
}