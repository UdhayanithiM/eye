package com.example.ambieye.api.model;

// This matches our schemas.User Pydantic model
public class UserResponse {
    int id;
    String email;
    String full_name;
    String role;
    String doctor_id_code;
    Integer linked_doctor_id;
    Integer age;
    String gender;

    // --- ADDED ALL MISSING FIELDS ---
    String dob;
    String fatherName;
    String motherName;
    String address;
    String securityQuestion1;
    String securityAnswer1;
    String securityQuestion2;
    String securityAnswer2;
    // --- END ---

    // --- Getters ---
    public int getId() { return id; }
    public String getEmail() { return email; }
    public String getFullName() { return full_name; }
    public String getRole() { return role; }
    public String getDoctorIdCode() { return doctor_id_code; }
    public Integer getLinkedDoctorId() { return linked_doctor_id; }
    public Integer getAge() { return age; }
    public String getGender() { return gender; }

    // --- Getters for new fields ---
    public String getDob() { return dob; }
    public String getFatherName() { return fatherName; }
    public String getMotherName() { return motherName; }
    public String getAddress() { return address; }
    public String getSecurityQuestion1() { return securityQuestion1; }
    public String getSecurityAnswer1() { return securityAnswer1; }
    public String getSecurityQuestion2() { return securityQuestion2; }
    public String getSecurityAnswer2() { return securityAnswer2; }
}