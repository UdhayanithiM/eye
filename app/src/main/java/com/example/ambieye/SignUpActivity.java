package com.example.ambieye;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.AutoCompleteTextView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import java.io.Serializable;
import java.util.Calendar;
import java.util.regex.Pattern;

public class SignUpActivity extends AppCompatActivity {

    // MODIFICATION: Updated to match all new fields in the XML
    private TextInputEditText nameInput, emailInput, passwordInput, confirmPasswordInput, dobInput;
    private Button nextBtn;
    private TextView loginText;
    private AutoCompleteTextView roleSpinner;
    private RadioGroup genderRadioGroup;

    // Password validation pattern (8+ chars, 1 capital, 1 number)
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^" +
                    "(?=.*[0-9])" +         // at least 1 digit
                    "(?=.*[A-Z])" +        // at least 1 upper case letter
                    ".{8,}" +               // at least 8 characters
                    "$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // MODIFICATION: Finding all new views
        nameInput = findViewById(R.id.nameInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput);
        dobInput = findViewById(R.id.dobInput);
        genderRadioGroup = findViewById(R.id.genderRadioGroup);
        loginText = findViewById(R.id.loginText); // This is the blue "Login" link
        roleSpinner = findViewById(R.id.roleSpinner);
        nextBtn = findViewById(R.id.nextBtn);

        // --- Setup Role Spinner ---
        String[] userRoles = getResources().getStringArray(R.array.user_roles);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                userRoles
        );
        roleSpinner.setAdapter(adapter);

        // --- MODIFICATION: Setup Date of Birth Picker ---
        dobInput.setOnClickListener(v -> showDatePickerDialog());

        // --- MODIFICATION: Setup Sign Up Button ---
        nextBtn.setOnClickListener(v -> validateAndProceed());

        // --- MODIFICATION: Setup Login Link ---
        loginText.setOnClickListener(v -> {
            Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void showDatePickerDialog() {
        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                SignUpActivity.this,
                (view, year1, month1, dayOfMonth) -> {
                    // month1 is 0-indexed, so add 1
                    String date = dayOfMonth + "/" + (month1 + 1) + "/" + year1;
                    dobInput.setText(date);
                },
                year, month, day);

        // Prevent users from selecting future dates
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void validateAndProceed() {
        // Get all values from the form
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String confirmPassword = confirmPasswordInput.getText().toString().trim();
        String role = roleSpinner.getText().toString();
        String dob = dobInput.getText().toString().trim();

        String gender = "";
        int selectedGenderId = genderRadioGroup.getCheckedRadioButtonId();
        if (selectedGenderId == R.id.radioMale) {
            gender = "Male";
        } else if (selectedGenderId == R.id.radioFemale) {
            gender = "Female";
        }

        // --- MODIFICATION: Full validation ---
        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || role.isEmpty() || dob.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (gender.isEmpty()) {
            Toast.makeText(this, "Please select a gender", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            passwordInput.setError("Please enter a valid email");
            passwordInput.requestFocus();
            return;
        }

        // Fulfills your "caps one and number 8 character" request
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            passwordInput.setError("Password must be 8+ chars, with 1 capital and 1 number");
            passwordInput.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            confirmPasswordInput.setError("Passwords do not match");
            confirmPasswordInput.requestFocus();
            return;
        }
        // --- End of Validation ---


        // Validation successful, pass all data to the next activity
        // This matches your project's original flow of using PersonalDetailsActivity
        Intent intent = new Intent(SignUpActivity.this, PersonalDetailsActivity.class);
        intent.putExtra("USER_NAME", name);
        intent.putExtra("USER_EMAIL", email);
        intent.putExtra("USER_PASSWORD", password);
        intent.putExtra("USER_ROLE", role);
        intent.putExtra("USER_GENDER", gender);
        intent.putExtra("USER_DOB", dob);
        startActivity(intent);
    }


    // This static class is part of your old code, it is not used by this
    // activity but may be used by PersonalDetailsActivity.
    public static class User implements Serializable {
        String name, email, password, role, doctorId;
        String age, dob, gender, fatherName, motherName, address;
        String securityQuestion1, securityAnswer1, securityQuestion2, securityAnswer2;

        public User(String name, String email, String password, String role) {
            this.name = name;
            this.email = email;
            this.password = password;
            this.role = role;
        }

        public User(String name, String email, String password, String role, String securityQuestion1, String securityAnswer1, String securityQuestion2, String securityAnswer2, String doctorId) {
            this.name = name;
            this.email = email;
            this.password = password;
            this.role = role;
            this.securityQuestion1 = securityQuestion1;
            this.securityAnswer1 = securityAnswer1;
            this.securityQuestion2 = securityAnswer2;
            this.securityAnswer2 = securityAnswer2;
            this.doctorId = doctorId;
        }
    }
}