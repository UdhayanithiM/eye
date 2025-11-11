package com.example.ambieye.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;
import java.util.List;

// Model imports
import com.example.ambieye.api.model.LoginRequest;
import com.example.ambieye.api.model.LoginResponse;
import com.example.ambieye.api.model.RegisterRequest;
import com.example.ambieye.api.model.UserResponse;
import com.example.ambieye.api.model.DoctorLinkRequest;
import com.example.ambieye.api.model.QueryResponse;
import com.example.ambieye.api.model.PatientInfoResponse;
import com.example.ambieye.api.model.QueryCreateRequest;
import com.example.ambieye.api.model.QueryMessageRequest;
import com.example.ambieye.api.model.QueryMessageResponse;
import com.example.ambieye.api.model.GameSessionResponse;
import com.example.ambieye.api.model.GameSessionRequest;

/**
 * Interface defining all the API endpoints for Retrofit.
 */
public interface ApiService {

    // ... (registerUser, loginUser, getMyProfile, linkDoctor, etc. are all correct) ...

    @POST("register/")
    Call<UserResponse> registerUser(@Body RegisterRequest registerRequest);

    @POST("login/")
    Call<LoginResponse> loginUser(@Body LoginRequest loginRequest);

    @GET("users/me/")
    Call<UserResponse> getMyProfile(@Header("Authorization") String token);

    @POST("users/me/link-doctor/")
    Call<UserResponse> linkDoctor(
            @Header("Authorization") String token,
            @Body DoctorLinkRequest doctorLinkRequest
    );

    @GET("queries/me/")
    Call<List<QueryResponse>> getMyQueries(@Header("Authorization") String token);

    @GET("patients/me/")
    Call<List<PatientInfoResponse>> getMyPatients(@Header("Authorization") String token);

    @POST("queries/")
    Call<QueryResponse> createQuery(
            @Header("Authorization") String token,
            @Body QueryCreateRequest request
    );

    @GET("queries/{query_id}/")
    Call<QueryResponse> getQueryDetails(
            @Header("Authorization") String token,
            @Path("query_id") int queryId
    );

    @POST("queries/{query_id}/messages/")
    Call<QueryMessageResponse> postMessage(
            @Header("Authorization") String token,
            @Path("query_id") int queryId,
            @Body QueryMessageRequest request
    );

    @GET("game-sessions/me/")
    Call<List<GameSessionResponse>> getMyGameSessions(@Header("Authorization") String token);

    @POST("game-sessions/")
    Call<GameSessionResponse> postGameSession(
            @Header("Authorization") String token,
            @Body GameSessionRequest gameSessionRequest
    );

}