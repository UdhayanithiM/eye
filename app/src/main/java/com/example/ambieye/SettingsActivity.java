package com.example.ambieye;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri; // <-- ADDED
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar; // <-- ADDED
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

import de.hdodenhof.circleimageview.CircleImageView; // <-- ADDED
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SettingsActivity extends AppCompatActivity {

    private static final String TAG = "SettingsActivity";

    private TextView userName, userEmail, addDoctorText;
    private ImageView addDoctorIcon;
    private CardView addDoctorCard;
    private CircleImageView profileImage; // <-- ADDED

    private AppDatabase db;
    private ExecutorService executor;
    private ApiService apiService;

    private int localUserId;
    private UserEntity currentUserEntity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // --- ADDED: Setup Back Button ---
        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        // --- END ---

        localUserId = getIntent().getIntExtra("LOCAL_USER_ID", -1);
        if (localUserId == -1) {
            Toast.makeText(this, R.string.error_user_id_not_found, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();
        apiService = RetrofitClient.getApiService();

        userName = findViewById(R.id.userName);
        userEmail = findViewById(R.id.userEmail);
        profileImage = findViewById(R.id.profileImage); // <-- ADDED
        Button editProfileBtn = findViewById(R.id.editProfileBtn);
        addDoctorCard = findViewById(R.id.addDoctorCard);
        Button logoutBtn = findViewById(R.id.logoutBtn);
        Button deleteAccountBtn = findViewById(R.id.deleteAccountBtn);
        addDoctorIcon = findViewById(R.id.addDoctorIcon);
        addDoctorText = findViewById(R.id.addDoctorText);

        loadPatientInfo();

        editProfileBtn.setOnClickListener(v -> {
            if (currentUserEntity != null) {
                Intent intent = new Intent(this, EditProfileActivity.class);
                intent.putExtra("LOCAL_USER_ID", localUserId);
                startActivity(intent);
            } else {
                Toast.makeText(this, R.string.error_user_data_not_available, Toast.LENGTH_SHORT).show();
            }
        });

        // --- REMOVED: Redundant Click Listener ---
        // The real listener is set in updateDoctorCardUI() after data loads.
        /*
        addDoctorCard.setOnClickListener(v -> {
            Log.d(TAG, "Doctor card clicked!");
            Toast.makeText(this, R.string.toast_card_clicked, Toast.LENGTH_SHORT).show();
            showAddDoctorDialog();
        });
        */

        logoutBtn.setOnClickListener(v -> {
            clearAuthToken();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        deleteAccountBtn.setOnClickListener(v ->
                Toast.makeText(this, R.string.toast_delete_account, Toast.LENGTH_SHORT).show());
    }

    private void showAddDoctorDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_doctor, null);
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
                Toast.makeText(this, R.string.error_enter_doctor_id, Toast.LENGTH_SHORT).show();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void linkToDoctor(String doctorCode, AlertDialog dialog) {
        Toast.makeText(this, R.string.toast_connecting_doctor, Toast.LENGTH_SHORT).show();

        String authToken = getAuthToken();
        if (authToken == null) {
            Toast.makeText(this, R.string.error_not_logged_in, Toast.LENGTH_SHORT).show();
            return;
        }

        DoctorLinkRequest request = new DoctorLinkRequest(doctorCode);

        apiService.linkDoctor(authToken, request).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(@NonNull Call<UserResponse> call, @NonNull Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserResponse userResponse = response.body();

                    executor.execute(() -> {
                        if (currentUserEntity != null) {
                            currentUserEntity.linkedDoctorId = userResponse.getLinkedDoctorId();
                            db.userDao().update(currentUserEntity);
                        }
                        runOnUiThread(SettingsActivity.this::loadPatientInfo);
                    });

                    Toast.makeText(SettingsActivity.this, R.string.toast_link_success, Toast.LENGTH_LONG).show();
                    dialog.dismiss();

                } else {
                    String errorMsg = getString(R.string.error_link_failed);
                    if (response.code() == 404) {
                        errorMsg = getString(R.string.error_doctor_not_found);
                    }
                    Toast.makeText(SettingsActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<UserResponse> call, @NonNull Throwable t) {
                Toast.makeText(SettingsActivity.this,
                        getString(R.string.error_network, t.getMessage()), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadPatientInfo() {
        executor.execute(() -> {
            currentUserEntity = db.userDao().findById(localUserId);
            runOnUiThread(() -> {
                if (currentUserEntity != null) {
                    userName.setText(currentUserEntity.fullName);
                    userEmail.setText(currentUserEntity.email);
                    updateDoctorCardUI();

                    // --- ADDED: Load profile image ---
                    if (currentUserEntity.profileImageUri != null && !currentUserEntity.profileImageUri.isEmpty()) {
                        try {
                            profileImage.setImageURI(Uri.parse(currentUserEntity.profileImageUri));
                        } catch (Exception e) {
                            Log.e(TAG, "Error loading image URI", e);
                            profileImage.setImageResource(R.drawable.ic_profile_placeholder);
                        }
                    } else {
                        profileImage.setImageResource(R.drawable.ic_profile_placeholder);
                    }
                    // --- END ---

                } else {
                    userName.setText(R.string.default_user_name);
                    userEmail.setText(R.string.default_user_email);
                }
            });
        });
    }

    private void updateDoctorCardUI() {
        if (addDoctorCard == null || addDoctorIcon == null || addDoctorText == null)
            return;

        boolean linked = currentUserEntity != null && currentUserEntity.linkedDoctorId != null;

        // Always clickable so user can re-link
        addDoctorCard.setClickable(true);

        if (linked) {
            addDoctorText.setText(R.string.text_linked_to_doctor);
            addDoctorText.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            addDoctorIcon.setImageResource(R.drawable.ic_add_doctor); // You could change this to ic_check
            addDoctorIcon.setColorFilter(ContextCompat.getColor(this, R.color.state_success));
        } else {
            addDoctorText.setText(R.string.settings_add_doctor);
            addDoctorText.setTextColor(ContextCompat.getColor(this, R.color.brand_primary));
            addDoctorIcon.setImageResource(R.drawable.ic_add_doctor);
            addDoctorIcon.setColorFilter(ContextCompat.getColor(this, R.color.brand_primary));
        }

        // This is the correct place for this listener
        addDoctorCard.setOnClickListener(v -> {
            Log.d(TAG, "Doctor card clicked!");
            Toast.makeText(this, R.string.toast_opening_doctor_dialog, Toast.LENGTH_SHORT).show();
            showAddDoctorDialog();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // This will refresh the name and picture
        // after returning from EditProfileActivity
        loadPatientInfo();
    }

    private String getAuthToken() {
        SharedPreferences prefs = getSharedPreferences("EyeNovaPrefs", MODE_PRIVATE);
        return prefs.getString("AUTH_TOKEN", null);
    }

    private void clearAuthToken() {
        SharedPreferences prefs = getSharedPreferences("EyeNovaPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove("AUTH_TOKEN");
        editor.apply();
    }
}