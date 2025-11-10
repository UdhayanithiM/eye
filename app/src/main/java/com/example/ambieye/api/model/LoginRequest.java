// In file: api/model/LoginRequest.java
package com.example.ambieye.api.model;

// This class is used for FastAPI's OAuth2 form
// It *must* be 'username' and 'password'
public class LoginRequest {
    String username; // This will be our email
    String password;

    public LoginRequest(String email, String password) {
        this.username = email;
        this.password = password;
    }
}