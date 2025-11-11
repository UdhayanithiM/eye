package com.example.ambieye.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;
import java.util.List; // For getMyQueries and getMyPatients

// Model imports
import com.example.ambieye.api.model.LoginRequest;
import com.example.ambieye.api.model.LoginResponse;
import com.example.ambieye.api.model.RegisterRequest;
import com.example.ambieye.api.model.UserResponse;
import com.example.ambieye.api.model.DoctorLinkRequest;
import com.example.ambieye.api.model.QueryResponse; // For getMyQueries
import com.example.ambieye.api.model.PatientInfoResponse;
import com.example.ambieye.api.model.QueryCreateRequest;
import com.example.ambieye.api.model.QueryMessageRequest;  // <-- 1. ADDED THIS IMPORT
import com.example.ambieye.api.model.QueryMessageResponse; // <-- 2. ADDED THIS IMPORT

/**
 * Interface defining all the API endpoints for Retrofit.
 */
public interface ApiService {

    /**
     * Endpoint to register a new user.
     * @param registerRequest The user's registration details.
     * @return A Call object for the UserResponse.
     */
    @POST("register/")
    Call<UserResponse> registerUser(@Body RegisterRequest registerRequest);

    /**
     * Endpoint to log in an existing user.
     * @param loginRequest The user's login credentials.
     * @return A Call object for the LoginResponse (which includes the token).
     */
    @POST("login/")
    Call<LoginResponse> loginUser(@Body LoginRequest loginRequest);

    /**
     * Endpoint to get the profile of the currently authenticated user.
     * @param token The user's authentication token (e.g., "Token <your_token>").
     * @return A Call object for the UserResponse.
     */
    @GET("users/me/")
    Call<UserResponse> getMyProfile(@Header("Authorization") String token);

    /**
     * Endpoint to link the user's account to a doctor.
     * @param token The user's authentication token.
     * @param doctorLinkRequest The request body containing the doctor's ID.
     * @return A Call object for the updated UserResponse.
     */
    @POST("users/me/link-doctor/")
    Call<UserResponse> linkDoctor(
            @Header("Authorization") String token,
            @Body DoctorLinkRequest doctorLinkRequest
    );

    /**
     * Endpoint to get all vision queries submitted by the authenticated user.
     * @param token The user's authentication token.
     * @return A Call object for a List of QueryResponse objects.
     */
    @GET("queries/me/")
    Call<List<QueryResponse>> getMyQueries(@Header("Authorization") String token);

    /**
     * Endpoint to get all patients linked to the authenticated doctor.
     * @param token The doctor's authentication token.
     * @return A Call object for a List of PatientInfoResponse objects.
     */
    @GET("patients/me/")
    Call<List<PatientInfoResponse>> getMyPatients(@Header("Authorization") String token);

    /**
     * Endpoint to create a new query thread.
     * @param token The user's authentication token.
     * @param request The query data (subject, urgency, first message).
     * @return A Call object for the newly created QueryResponse.
     */
    @POST("queries/")
    Call<QueryResponse> createQuery(
            @Header("Authorization") String token,
            @Body QueryCreateRequest request
    );

    // --- 3. ADDED THIS METHOD ---
    /**
     * Endpoint to get the details and all messages for a single query.
     * @param token The user's authentication token.
     * @param queryId The ID of the query to fetch.
     * @return A Call object for the full QueryResponse.
     */
    @GET("queries/{query_id}/")
    Call<QueryResponse> getQueryDetails(
            @Header("Authorization") String token,
            @Path("query_id") int queryId
    );

    // --- 4. AND ADDED THIS METHOD ---
    /**
     * Endpoint to send a new message in an existing query.
     * @param token The user's authentication token.
     * @param queryId The ID of the query to post to.
     * @param request The message text.
     * @return A Call object for the new QueryMessageResponse.
     */
    @POST("queries/{query_id}/messages/")
    Call<QueryMessageResponse> postMessage(
            @Header("Authorization") String token,
            @Path("query_id") int queryId,
            @Body QueryMessageRequest request
    );

}