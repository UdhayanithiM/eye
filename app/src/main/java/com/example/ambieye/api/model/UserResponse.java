// In file: api/model/UserResponse.java
package com.example.ambieye.api.model;

// This matches our schemas.User Pydantic model
public class UserResponse {
    int id;
    String email;
    String full_name;
    String role;

    // --- ADDED MISSING FIELDS ---
    String doctor_id_code;
    Integer linked_doctor_id;
    Integer age;
    String gender;

    // --- Getters ---
    public int getId() { return id; }
    public String getEmail() { return email; }
    public String getFullName() { return full_name; }
    public String getRole() { return role; }
    public String getDoctorIdCode() { return doctor_id_code; }
    public Integer getLinkedDoctorId() { return linked_doctor_id; }
    public Integer getAge() { return age; }
    public String getGender() { return gender; }
}