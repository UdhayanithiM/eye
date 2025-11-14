// In file: api/RetrofitClient.java
package com.example.ambieye.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // --- THIS IS CRITICAL ---
    // This must be your computer's IP address.
    // '127.0.0.1' or 'localhost' WILL NOT WORK from the Android emulator.
    // Find your IP with 'ipconfig' (Windows) or 'ifconfig' (Mac/Linux)
    public static final String BASE_URL = "http://192.168.31.246:8000/"; // <-- CORRECT // <-- Change this!

    private static Retrofit retrofit = null;

    public static ApiService getApiService() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(ApiService.class);
    }
}