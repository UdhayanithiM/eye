// In file: api/model/LoginResponse.java
package com.example.ambieye.api.model;

// This class matches the JSON response from our /login/ endpoint
public class LoginResponse {
    String access_token;
    String token_type;

    public String getAccessToken() {
        return access_token;
    }
}