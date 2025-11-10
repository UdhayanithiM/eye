package com.example.ambieye;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
// We no longer need this, as the LinearLayout was removed from the new XML
// import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
// Import the new FloatingActionButton
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class PatientDetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_details);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false); // Title is handled by the collapsing layout
        }

        TextView patientNameValue = findViewById(R.id.patientNameValue);
        TextView patientEmailValue = findViewById(R.id.patientEmailValue);

        // --- FIX 1 ---
        // Find the FloatingActionButton with the new ID
        FloatingActionButton editProfileFab = findViewById(R.id.editProfileFab);

        // --- FIX 2 ---
        // The "addDoctorButton" LinearLayout no longer exists in this XML,
        // so we must remove all references to it.
        // LinearLayout addDoctorButton = findViewById(R.id.addDoctorButton); // <-- DELETE THIS LINE

        SignUpActivity.User user = (SignUpActivity.User) getIntent().getSerializableExtra("USER");

        if (user != null) {
            patientNameValue.setText(user.name);
            patientEmailValue.setText(user.email);
        }

        // --- FIX 3 ---
        // Attach the click listener to the new FloatingActionButton
        editProfileFab.setOnClickListener(v -> {
            Intent intent = new Intent(PatientDetailsActivity.this, EditProfileActivity.class);
            intent.putExtra("USER", user);
            startActivity(intent);
        });

        // --- FIX 4 ---
        // This line must be deleted because addDoctorButton was removed.
        // addDoctorButton.setOnClickListener(v -> showAddDoctorDialog()); // <-- DELETE THIS LINE
    }

    // --- FIX 5 ---
    // This entire method is now "dead code" because nothing calls it anymore.
    // You can safely delete it, as the "Add Doctor" button is not in your new layout.
    /*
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
            String doctorId = etDoctorId.getText().toString();
            if (!doctorId.isEmpty()) {
                // TODO: Implement doctor ID verification logic
                Toast.makeText(this, "Doctor ID Submitted: " + doctorId, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }
    */

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}