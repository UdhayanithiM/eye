package com.example.ambieye;

import android.os.Bundle;
import android.text.Editable; // Import this
import android.text.TextWatcher; // Import this
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

// Import the new components you are using
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class PatientListActivity extends AppCompatActivity {

    private PatientListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_list);

        // --- FIX 1: Use the Toolbar for navigation ---
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // --- FIX 2: All these IDs were removed from the new XML ---
        // ImageButton backButton = findViewById(R.id.backButton);
        // backButton.setOnClickListener(v -> finish());
        // TextView doctorNameLabel = findViewById(R.id.doctorNameLabel);
        // String username = getIntent().getStringExtra("USERNAME");
        // doctorNameLabel.setText("Dr. " + username);

        RecyclerView patientRecyclerView = findViewById(R.id.patientRecyclerView);
        patientRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // --- FIX 3: Use the new TextInputEditText for searching ---
        TextInputEditText patientSearchInput = findViewById(R.id.patientSearchInput);

        List<SignUpActivity.User> patientList = new ArrayList<>();
        for (SignUpActivity.User user : SignUpActivity.users) {
            if (user.role.equals("Patient")) {
                patientList.add(user);
            }
        }

        adapter = new PatientListAdapter(this, patientList);
        patientRecyclerView.setAdapter(adapter);

        // --- FIX 4: Use addTextChangedListener for the TextInputEditText ---
        patientSearchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // When text changes, filter the adapter
                if (adapter != null) {
                    adapter.getFilter().filter(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Not needed
            }
        });
    }
}