package com.example.ambieye;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import de.hdodenhof.circleimageview.CircleImageView;

public class EditProfileActivity extends AppCompatActivity {

    // --- MODIFICATION: Removed etUsername ---
    private TextInputEditText etFullName, etEmail, etAge, etGender, etPhoneNumber,
            etAddress, etFatherName, etMotherName;
    private Button btnCancel, btnSaveChanges;
    private CircleImageView profileImage;

    private AppDatabase db;
    private ExecutorService executor;
    private int localUserId;
    private UserEntity currentUserEntity;

    private ActivityResultLauncher<PickVisualMediaRequest> pickMediaLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        localUserId = getIntent().getIntExtra("LOCAL_USER_ID", -1);
        if (localUserId == -1) {
            Toast.makeText(this, "Error: User ID not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Edit Profile");
        }

        profileImage = findViewById(R.id.profileImage);
        etFullName = findViewById(R.id.etFullName);
        // --- MODIFICATION: Removed etUsername ---
        etEmail = findViewById(R.id.etEmail);
        etAge = findViewById(R.id.etAge);
        etGender = findViewById(R.id.etGender);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etAddress = findViewById(R.id.etAddress);
        etFatherName = findViewById(R.id.etFatherName);
        etMotherName = findViewById(R.id.etMotherName);

        btnCancel = findViewById(R.id.btnCancel);
        btnSaveChanges = findViewById(R.id.btnSaveChanges);

        setupPhotoPicker();
        loadUserProfile();

        btnCancel.setOnClickListener(v -> finish());
        btnSaveChanges.setOnClickListener(v -> saveChanges());
    }

    private void loadUserProfile() {
        executor.execute(() -> {
            currentUserEntity = db.userDao().findById(localUserId);
            runOnUiThread(() -> {
                if (currentUserEntity != null) {
                    populateFields();
                } else {
                    Toast.makeText(this, "Error: Could not load user data.", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void populateFields() {
        if (currentUserEntity == null) return;

        etFullName.setText(currentUserEntity.fullName);
        // --- MODIFICATION: Removed etUsername ---
        etEmail.setText(currentUserEntity.email);
        etAge.setText(currentUserEntity.age);
        etGender.setText(currentUserEntity.gender);
        etAddress.setText(currentUserEntity.address);
        etFatherName.setText(currentUserEntity.fatherName);
        etMotherName.setText(currentUserEntity.motherName);

        if (currentUserEntity.profileImageUri != null && !currentUserEntity.profileImageUri.isEmpty()) {
            Uri imageUri = Uri.parse(currentUserEntity.profileImageUri);
            Glide.with(this)
                    .load(imageUri)
                    .placeholder(R.drawable.ic_profile_placeholder)
                    .error(R.drawable.ic_profile_placeholder)
                    .into(profileImage);
        } else {
            profileImage.setImageResource(R.drawable.ic_profile_placeholder);
        }
    }

    private void saveChanges() {
        if (currentUserEntity == null) {
            Toast.makeText(this, "Error: Cannot save data.", Toast.LENGTH_SHORT).show();
            return;
        }

        executor.execute(() -> {
            currentUserEntity.fullName = etFullName.getText().toString().trim();
            // --- MODIFICATION: Removed etUsername ---
            currentUserEntity.email = etEmail.getText().toString().trim();
            currentUserEntity.age = etAge.getText().toString().trim();
            currentUserEntity.gender = etGender.getText().toString().trim();
            currentUserEntity.address = etAddress.getText().toString().trim();
            currentUserEntity.fatherName = etFatherName.getText().toString().trim();
            currentUserEntity.motherName = etMotherName.getText().toString().trim();

            db.userDao().update(currentUserEntity);

            runOnUiThread(() -> {
                Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupPhotoPicker() {

        pickMediaLauncher = registerForActivityResult(
                new ActivityResultContracts.PickVisualMedia(),
                uri -> {
                    if (uri != null) {
                        Log.d("PhotoPicker", "Selected URI: " + uri);

                        try {
                            getContentResolver().takePersistableUriPermission(
                                    uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );
                        } catch (Exception e) {
                            Log.e("PhotoPicker", "Failed URI permission", e);
                        }

                        if (currentUserEntity != null) {
                            currentUserEntity.profileImageUri = uri.toString();
                        }

                        Glide.with(this)
                                .load(uri)
                                .placeholder(R.drawable.ic_profile_placeholder)
                                .error(R.drawable.ic_profile_placeholder)
                                .into(profileImage);

                    } else {
                        Log.d("PhotoPicker", "No media selected");
                    }
                }
        );

        profileImage.setOnClickListener(v -> {
            pickMediaLauncher.launch(
                    new PickVisualMediaRequest.Builder()
                            .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                            .build()
            );
        });
    }
}