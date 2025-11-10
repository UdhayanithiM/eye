package com.example.ambieye;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.example.ambieye.api.ApiService;
import com.example.ambieye.api.RetrofitClient;
import com.example.ambieye.api.model.DoctorLinkRequest;
import com.example.ambieye.api.model.UserResponse;
import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SettingsActivity extends AppCompatActivity {

    private static final String TAG = "SettingsActivity";

    private TextView userName, userEmail;
    private ImageView addDoctorIcon;
    private TextView addDoctorText;
    private CardView addDoctorCard;

    private AppDatabase db;
    private ExecutorService executor;
    private ApiService apiService;

    private int localUserId;
    private UserEntity currentUserEntity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Get user ID from intent
        localUserId = getIntent().getIntExtra("LOCAL_USER_ID", -1);
        if (localUserId == -1) {
            Toast.makeText(this, "Error: User ID not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Initialize core components
        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();
        apiService = RetrofitClient.getApiService();

        // Bind views
        userName = findViewById(R.id.userName);
        userEmail = findViewById(R.id.userEmail);
        Button editProfileBtn = findViewById(R.id.editProfileBtn);
        addDoctorCard = findViewById(R.id.addDoctorCard);

        Button logoutBtn = findViewById(R.id.logoutBtn);
        Button deleteAccountBtn = findViewById(R.id.deleteAccountBtn);
        addDoctorIcon = findViewById(R.id.addDoctorIcon);
        addDoctorText = findViewById(R.id.addDoctorText);

        // Load user info
        loadPatientInfo();

        // Edit profile
        editProfileBtn.setOnClickListener(v -> {
            if (currentUserEntity != null) {
                Intent intent = new Intent(SettingsActivity.this, EditProfileActivity.class);
                intent.putExtra("LOCAL_USER_ID", localUserId);
                startActivity(intent);
            } else {
                Toast.makeText(this, "User data not available.", Toast.LENGTH_SHORT).show();
            }
        });

        // ✅ Fixed Click: Attach listener directly
        addDoctorCard.setOnClickListener(v -> {
            Log.d(TAG, "Doctor card clicked!");
            Toast.makeText(this, "Card clicked!", Toast.LENGTH_SHORT).show();
            showAddDoctorDialog();
        });

        // Logout
        logoutBtn.setOnClickListener(v -> {
            clearAuthToken();
            Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Delete Account
        deleteAccountBtn.setOnClickListener(v -> {
            Toast.makeText(this, "Delete Account Clicked", Toast.LENGTH_SHORT).show();
        });
    }

    /**
     * Show dialog to link with doctor
     */
    private void showAddDoctorDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_doctor, null);
        builder.setView(dialogView);

        final EditText etDoctorId = dialogView.findViewById(R.id.etDoctorId);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnSubmit = dialogView.findViewById(R.id.btnSubmit);

        final AlertDialog dialog = builder.create();

        btnSubmit.setOnClickListener(v -> {
            String doctorCode = etDoctorId.getText().toString().trim();
            if (!doctorCode.isEmpty()) {
                linkToDoctor(doctorCode, dialog);
            } else {
                Toast.makeText(SettingsActivity.this, "Please enter a Doctor ID.", Toast.LENGTH_SHORT).show();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    /**
     * API call to link user with a doctor
     */
    private void linkToDoctor(String doctorCode, AlertDialog dialog) {
        Toast.makeText(this, "Connecting to doctor...", Toast.LENGTH_SHORT).show();

        String authToken = getAuthToken();
        if (authToken == null) {
            Toast.makeText(this, "Error: Not logged in. Please restart app.", Toast.LENGTH_SHORT).show();
            return;
        }

        DoctorLinkRequest request = new DoctorLinkRequest(doctorCode);

        apiService.linkDoctor(authToken, request).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserResponse userResponse = response.body();

                    executor.execute(() -> {
                        if (currentUserEntity != null) {
                            currentUserEntity.linkedDoctorId = userResponse.getLinkedDoctorId();
                            db.userDao().update(currentUserEntity);
                        }
                        runOnUiThread(SettingsActivity.this::loadPatientInfo);
                    });

                    Toast.makeText(SettingsActivity.this, "Successfully linked to doctor!", Toast.LENGTH_LONG).show();
                    dialog.dismiss();

                } else {
                    String errorMsg = "Failed to link. Please check the code.";
                    if (response.code() == 404) {
                        errorMsg = "Doctor code not found.";
                    }
                    Toast.makeText(SettingsActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                Toast.makeText(SettingsActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Load user data from local DB
     */
    private void loadPatientInfo() {
        executor.execute(() -> {
            currentUserEntity = db.userDao().findById(localUserId);

            runOnUiThread(() -> {
                if (currentUserEntity != null) {
                    userName.setText(currentUserEntity.fullName);
                    userEmail.setText(currentUserEntity.email);
                    updateDoctorCardUI();
                } else {
                    userName.setText("Patient User");
                    userEmail.setText("N/A");
                }
            });
        });
    }

    /**
     * Update doctor link UI based on user data
     */
    private void updateDoctorCardUI() {
        if (addDoctorCard == null || addDoctorIcon == null || addDoctorText == null)
            return;

        boolean linked = currentUserEntity != null && currentUserEntity.linkedDoctorId != null;

        if (linked) {
            addDoctorCard.setClickable(false);
            addDoctorText.setText("Linked to Doctor");
            addDoctorText.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            addDoctorIcon.setImageResource(R.drawable.ic_add_doctor);
            addDoctorIcon.setColorFilter(ContextCompat.getColor(this, R.color.state_success));
        } else {
            addDoctorCard.setClickable(true);
            addDoctorText.setText(R.string.settings_add_doctor);
            addDoctorText.setTextColor(ContextCompat.getColor(this, R.color.brand_primary));
            addDoctorIcon.setImageResource(R.drawable.ic_add_doctor);
            addDoctorIcon.setColorFilter(ContextCompat.getColor(this, R.color.brand_primary));

            // Ensure listener stays attached
            addDoctorCard.setOnClickListener(v -> {
                Log.d(TAG, "Doctor card clicked!");
                Toast.makeText(this, "Card clicked!", Toast.LENGTH_SHORT).show();
                showAddDoctorDialog();
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPatientInfo();
    }

    /**
     * Get auth token from shared preferences
     */
    private String getAuthToken() {
        SharedPreferences prefs = getSharedPreferences("EyeNovaPrefs", MODE_PRIVATE);
        return prefs.getString("AUTH_TOKEN", null);
    }

    /**
     * Clear authentication token
     */
    private void clearAuthToken() {
        SharedPreferences prefs = getSharedPreferences("EyeNovaPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove("AUTH_TOKEN");
        editor.apply();
    }
}
