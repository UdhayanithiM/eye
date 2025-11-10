// In file: api/model/RegisterRequest.java
package com.example.ambieye.api.model;

// This matches our schemas.UserCreate Pydantic model
public class RegisterRequest {
    String email;
    String full_name;
    String password;
    String role;

    public RegisterRequest(String email, String fullName, String password, String role) {
        this.email = email;
        this.full_name = fullName;
        this.password = password;
        this.role = role;
    }
}