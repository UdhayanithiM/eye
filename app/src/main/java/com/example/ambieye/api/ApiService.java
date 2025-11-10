// In file: api/ApiService.java
package com.example.ambieye.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;

// We need to create these Request/Response data classes
// (We will do this in the next step)
import com.example.ambieye.api.model.LoginRequest;
import com.example.ambieye.api.model.LoginResponse;
import com.example.ambieye.api.model.RegisterRequest;
import com.example.ambieye.api.model.UserResponse;

public interface ApiService {

    @POST("register/")
    Call<UserResponse> registerUser(@Body RegisterRequest registerRequest);

    @POST("login/")
    Call<LoginResponse> loginUser(@Body LoginRequest loginRequest);

    // We will pass the token in the 'Authorization' header
    @GET("users/me/")
    Call<UserResponse> getMyProfile(@Header("Authorization") String token);

    // --- Add other endpoints as needed ---
    // (We will add game-sessions, queries, etc. later)
}