package com.example.ambieye;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
// import android.widget.Spinner; // Remove this
import android.widget.AutoCompleteTextView; // Import this
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// --- ADD DATABASE IMPORTS ---
import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// --- ADD NEW API IMPORTS ---
import com.example.ambieye.api.ApiService;
import com.example.ambieye.api.RetrofitClient;
import com.example.ambieye.api.model.RegisterRequest;
import com.example.ambieye.api.model.UserResponse;
import java.io.IOException;
import retrofit2.Call;
import retrofit2.Response;
// --- END API IMPORTS ---

public class PersonalDetailsActivity extends AppCompatActivity {

    private EditText ageInput, dobInput, genderInput, fatherNameInput, motherNameInput, addressInput, securityAnswer1Input, securityAnswer2Input;
    // --- FIX SPINNER CAST ---
    private AutoCompleteTextView securityQuestion1Spinner, securityQuestion2Spinner;

    private AppDatabase db;
    private ExecutorService executor;
    private ApiService apiService;

    private String userName, userEmail, userPassword, userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_details);

        Intent intent = getIntent();
        userName = intent.getStringExtra("USER_NAME");
        userEmail = intent.getStringExtra("USER_EMAIL");
        userPassword = intent.getStringExtra("USER_PASSWORD");
        userRole = intent.getStringExtra("USER_ROLE");

        if (userEmail == null) {
            Toast.makeText(this, "Registration error, please restart.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // --- Initialize UI ---
        ageInput = findViewById(R.id.ageInput);
        dobInput = findViewById(R.id.dobInput);
        genderInput = findViewById(R.id.genderInput);
        fatherNameInput = findViewById(R.id.fatherNameInput);
        motherNameInput = findViewById(R.id.motherNameInput);
        addressInput = findViewById(R.id.addressInput);
        securityQuestion1Spinner = findViewById(R.id.securityQuestion1Spinner); // This is an AutoCompleteTextView
        securityAnswer1Input = findViewById(R.id.securityAnswer1Input);
        securityQuestion2Spinner = findViewById(R.id.securityQuestion2Spinner); // This is an AutoCompleteTextView
        securityAnswer2Input = findViewById(R.id.securityAnswer2Input);

        Button backBtn = findViewById(R.id.backBtn);
        Button submitBtn = findViewById(R.id.submitBtn);

        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();
        apiService = RetrofitClient.getApiService();

        // --- FIX SPINNER ADAPTER SETUP ---
        String[] questions = getResources().getStringArray(R.array.security_questions);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                questions
        );
        securityQuestion1Spinner.setAdapter(adapter);
        securityQuestion2Spinner.setAdapter(adapter);
        // --- END SPINNER FIX ---

        backBtn.setOnClickListener(v -> finish());

        submitBtn.setOnClickListener(v -> {
            String age = ageInput.getText().toString();
            String gender = genderInput.getText().toString();

            // --- FIX GETTING TEXT FROM SPINNER ---
            String question1 = securityQuestion1Spinner.getText().toString();
            String answer1 = securityAnswer1Input.getText().toString().trim();
            String question2 = securityQuestion2Spinner.getText().toString();
            String answer2 = securityAnswer2Input.getText().toString().trim();

            if (answer1.isEmpty() || answer2.isEmpty()) {
                Toast.makeText(this, "Please answer both security questions", Toast.LENGTH_SHORT).show();
                return;
            }
            if (question1.equals(question2)) {
                Toast.makeText(this, "Please select two different security questions", Toast.LENGTH_SHORT).show();
                return;
            }

            RegisterRequest registerRequest = new RegisterRequest(userEmail, userName, userPassword, userRole);

            executor.execute(() -> {
                try {
                    Call<UserResponse> call = apiService.registerUser(registerRequest);
                    Response<UserResponse> response = call.execute();

                    if (response.isSuccessful() && response.body() != null) {
                        UserResponse userResponse = response.body();

                        UserEntity newUser = new UserEntity();
                        newUser.serverId = userResponse.getId();
                        newUser.fullName = userResponse.getFullName();
                        newUser.email = userResponse.getEmail();
                        newUser.hashedPassword = userPassword;
                        newUser.role = userResponse.getRole();
                        newUser.doctor_id_code = userResponse.getDoctorIdCode(); // This line is now fixed
                        newUser.age = age;
                        newUser.gender = gender;
                        newUser.isSynced = true;

                        // --- SAVE SECURITY QUESTIONS ---
                        newUser.securityQuestion1 = question1;
                        newUser.securityAnswer1 = answer1;
                        newUser.securityQuestion2 = question2;
                        newUser.securityAnswer2 = answer2;
                        // --- END SAVE ---

                        db.userDao().insert(newUser);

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
        });
    }
}