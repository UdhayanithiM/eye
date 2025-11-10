// In file: api/model/UserResponse.java
package com.example.ambieye.api.model;

// This matches our schemas.User Pydantic model
public class UserResponse {
    int id;
    String email;
    String full_name;
    String role;

    // --- Getters ---
    public int getId() { return id; }
    public String getEmail() { return email; }
    public String getFullName() { return full_name; }
    public String getRole() { return role; }
}