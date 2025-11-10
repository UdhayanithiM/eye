package com.example.ambieye;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup; // Import this
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView; // Import this
import android.widget.Toast;

import androidx.annotation.NonNull; // Import this
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar; // Import this
import androidx.recyclerview.widget.LinearLayoutManager; // Import this
import androidx.recyclerview.widget.RecyclerView; // Import this

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;

public class ReminderActivity extends AppCompatActivity {

    // --- FIX 1: Change ListView to RecyclerView ---
    private RecyclerView remindersRecyclerView;
    private FloatingActionButton fabAddReminder;

    // --- FIX 2: Change ArrayAdapter to our new custom ReminderAdapter ---
    private ReminderAdapter adapter;
    private ArrayList<String> remindersList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder);

        // --- FIX 3: Set up the new MaterialToolbar ---
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.reminder_title); // Use string resource
        }

        // --- FIX 4: Find the new RecyclerView ID ---
        remindersRecyclerView = findViewById(R.id.remindersRecyclerView);
        fabAddReminder = findViewById(R.id.fabAddReminder);

        remindersList = new ArrayList<>();

        // --- FIX 5: Set up the RecyclerView with a LayoutManager and our new Adapter ---
        remindersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReminderAdapter(remindersList);
        remindersRecyclerView.setAdapter(adapter);
        // --------------------------------------------------------------------------

        fabAddReminder.setOnClickListener(v -> showAddReminderDialog());
    }

    // This method is perfectly fine, but we must override onOptionsItemSelected
    // to handle the toolbar's back button
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // Go back when the toolbar arrow is pressed
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAddReminderDialog() {
        // Inflate custom layout for the dialog
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_reminder, null);

        EditText etTitle = dialogView.findViewById(R.id.etReminderTitle);
        TextView tvDate = dialogView.findViewById(R.id.tvReminderDate);
        TextView tvTime = dialogView.findViewById(R.id.tvReminderTime);

        tvDate.setOnClickListener(v -> pickDate(tvDate));
        tvTime.setOnClickListener(v -> pickTime(tvTime));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false)
                .create();

        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnSave = dialogView.findViewById(R.id.btnSave);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String date = tvDate.getText().toString().trim();
            String time = tvTime.getText().toString().trim();

            if (title.isEmpty() || date.isEmpty() || time.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else {
                String reminder = "🕒 " + title + "\n📅 " + date + " | ⏰ " + time;
                remindersList.add(reminder);
                // This logic still works perfectly with the new adapter
                adapter.notifyDataSetChanged();
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    private void pickDate(TextView tvDate) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) ->
                        tvDate.setText(selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear),
                year, month, day);
        datePickerDialog.show();
    }

    private void pickTime(TextView tvTime) {
        final Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, selectedHour, selectedMinute) ->
                        tvTime.setText(String.format("%02d:%02d", selectedHour, selectedMinute)),
                hour, minute, true);
        timePickerDialog.show();
    }

    // --- FIX 6: Add a custom RecyclerView.Adapter ---
    // This simple adapter will display the strings from your remindersList
    // using the same simple_list_item_1 layout as the old ArrayAdapter.

    private static class ReminderAdapter extends RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder> {

        private final ArrayList<String> reminderList;

        ReminderAdapter(ArrayList<String> reminderList) {
            this.reminderList = reminderList;
        }

        @NonNull
        @Override
        public ReminderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            // Inflate the same simple list item layout the old adapter was using
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(android.R.layout.simple_list_item_1, parent, false);
            return new ReminderViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ReminderViewHolder holder, int position) {
            String reminderText = reminderList.get(position);
            holder.textView.setText(reminderText);
        }

        @Override
        public int getItemCount() {
            return reminderList.size();
        }

        // A ViewHolder to hold the simple_list_item_1's TextView
        static class ReminderViewHolder extends RecyclerView.ViewHolder {
            final TextView textView;

            ReminderViewHolder(View itemView) {
                super(itemView);
                // The ID for the TextView in simple_list_item_1 is text1
                textView = itemView.findViewById(android.R.id.text1);
            }
        }
    }
}