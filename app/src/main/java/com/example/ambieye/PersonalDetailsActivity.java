package com.example.ambieye;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.example.ambieye.api.ApiService;
import com.example.ambieye.api.RetrofitClient;
import com.example.ambieye.api.model.RegisterRequest;
import com.example.ambieye.api.model.UserResponse;
import java.io.IOException;
import retrofit2.Call;
import retrofit2.Response;

public class PersonalDetailsActivity extends AppCompatActivity {

    // These fields are correctly declared
    private TextInputEditText fatherNameInput, motherNameInput, addressInput, securityAnswer1Input, securityAnswer2Input;
    private AutoCompleteTextView securityQuestion1Spinner, securityQuestion2Spinner;

    private AppDatabase db;
    private ExecutorService executor;
    private ApiService apiService;

    private String userName, userEmail, userPassword, userRole, userGender, userDob;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_details);

        // --- Receive ALL data from SignUpActivity ---
        Intent intent = getIntent();
        userName = intent.getStringExtra("USER_NAME");
        userEmail = intent.getStringExtra("USER_EMAIL");
        userPassword = intent.getStringExtra("USER_PASSWORD");
        userRole = intent.getStringExtra("USER_ROLE");
        userGender = intent.getStringExtra("USER_GENDER");
        userDob = intent.getStringExtra("USER_DOB");

        if (userEmail == null) {
            Toast.makeText(this, "Registration error, please restart.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // --- Initialize fields ---
        fatherNameInput = findViewById(R.id.fatherNameInput);
        motherNameInput = findViewById(R.id.motherNameInput);
        addressInput = findViewById(R.id.addressInput);
        securityQuestion1Spinner = findViewById(R.id.securityQuestion1Spinner);
        securityAnswer1Input = findViewById(R.id.securityAnswer1Input);
        securityQuestion2Spinner = findViewById(R.id.securityQuestion2Spinner);
        securityAnswer2Input = findViewById(R.id.securityAnswer2Input);

        Button backBtn = findViewById(R.id.backBtn);
        Button submitBtn = findViewById(R.id.submitBtn);

        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();
        apiService = RetrofitClient.getApiService();

        // --- Setup Spinner Adapters ---
        String[] questions = getResources().getStringArray(R.array.security_questions);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                questions
        );
        securityQuestion1Spinner.setAdapter(adapter);
        securityQuestion2Spinner.setAdapter(adapter);

        backBtn.setOnClickListener(v -> finish());
        submitBtn.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {

        // --- FIX: Added null checks to prevent NullPointerException warnings ---
        String fatherName = (fatherNameInput.getText() != null) ? fatherNameInput.getText().toString().trim() : "";
        String motherName = (motherNameInput.getText() != null) ? motherNameInput.getText().toString().trim() : "";
        String address = (addressInput.getText() != null) ? addressInput.getText().toString().trim() : "";
        String question1 = (securityQuestion1Spinner.getText() != null) ? securityQuestion1Spinner.getText().toString() : "";
        String answer1 = (securityAnswer1Input.getText() != null) ? securityAnswer1Input.getText().toString().trim() : "";
        String question2 = (securityQuestion2Spinner.getText() != null) ? securityQuestion2Spinner.getText().toString() : "";
        String answer2 = (securityAnswer2Input.getText() != null) ? securityAnswer2Input.getText().toString().trim() : "";

        // Validation
        if (answer1.isEmpty() || answer2.isEmpty() || question1.isEmpty() || question2.isEmpty()) {
            Toast.makeText(this, "Please answer both security questions", Toast.LENGTH_SHORT).show();
            return;
        }
        if (question1.equals(question2)) {
            Toast.makeText(this, "Please select two different security questions", Toast.LENGTH_SHORT).show();
            return;
        }

        // --- MODIFICATION: Create the full request with ALL data ---
        RegisterRequest registerRequest = new RegisterRequest(
                userEmail, userName, userPassword, userRole,
                userDob, userGender, fatherName, motherName, address,
                question1, answer1, question2, answer2
        );
        // --- END ---

        executor.execute(() -> {
            try {
                // 1. Register the user on the server
                Call<UserResponse> call = apiService.registerUser(registerRequest);
                Response<UserResponse> response = call.execute();

                if (response.isSuccessful() && response.body() != null) {
                    UserResponse userResponse = response.body();

                    // 2. Create the local database entry with ALL data
                    UserEntity newUser = new UserEntity();

                    // --- Data from Server Response ---
                    newUser.serverId = userResponse.getId();
                    newUser.role = userResponse.getRole();
                    newUser.doctor_id_code = userResponse.getDoctorIdCode() != null ? userResponse.getDoctorIdCode() : "";

                    // --- Data from SignUpActivity (via Intent) ---
                    newUser.fullName = userName;
                    newUser.email = userEmail;
                    newUser.gender = userGender;
                    newUser.dob = userDob;

                    // --- Data from this Activity ---
                    newUser.fatherName = fatherName;
                    newUser.motherName = motherName;
                    newUser.address = address;
                    newUser.securityQuestion1 = question1;
                    newUser.securityAnswer1 = answer1;
                    newUser.securityQuestion2 = question2;
                    newUser.securityAnswer2 = answer2;

                    newUser.isSynced = true;

                    // 3. Save the complete user to the LOCAL database
                    db.userDao().insert(newUser);

                    // 4. Go to Login screen
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Sign Up Successful!", Toast.LENGTH_SHORT).show();
                        Intent loginIntent = new Intent(PersonalDetailsActivity.this, LoginActivity.class);
                        loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(loginIntent);
                        finish();
                    });

                } else {
                    String errorMsg = "Registration failed: " + response.code();
                    if (response.code() == 400) {
                        errorMsg = "User with this email already registered on server.";
                    }
                    String finalErrorMsg = errorMsg;
                    runOnUiThread(() ->
                            Toast.makeText(PersonalDetailsActivity.this, finalErrorMsg, Toast.LENGTH_LONG).show()
                    );
                }
            } catch (IOException e) {
                runOnUiThread(() ->
                        Toast.makeText(PersonalDetailsActivity.this, "Network error. Please try again.", Toast.LENGTH_SHORT).show()
                );
            }
        });
    }
}