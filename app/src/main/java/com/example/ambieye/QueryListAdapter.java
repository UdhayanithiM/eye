package com.example.ambieye;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ambieye.api.model.QueryResponse;
import com.google.android.material.chip.Chip;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects; // <-- ADD THIS IMPORT

public class QueryListAdapter extends RecyclerView.Adapter<QueryListAdapter.QueryViewHolder> {

    private List<QueryResponse> queryList;
    private Context context;
    private DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // --- ADDED THESE 2 FIELDS ---
    private int localUserId;
    private String userRole; // "Patient" or "Doctor"

    // --- UPDATED CONSTRUCTOR ---
    public QueryListAdapter(Context context, List<QueryResponse> queryList, int localUserId, String userRole) {
        this.context = context;
        this.queryList = queryList;
        this.localUserId = localUserId;
        this.userRole = userRole;
    }

    @NonNull
    @Override
    public QueryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_query, parent, false);
        return new QueryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull QueryViewHolder holder, int position) {
        QueryResponse query = queryList.get(position);

        // 1. Set Query Title
        holder.tvQueryTitle.setText(query.getSubject());

        // 2. Set Status and Color
        holder.tvStatus.setText(query.getStatus());
        if ("Pending".equalsIgnoreCase(query.getStatus())) {
            holder.tvStatus.setChipBackgroundColorResource(R.color.state_warning_container);
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.state_warning));
        } else {
            holder.tvStatus.setChipBackgroundColorResource(R.color.state_success_container);
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.state_success));
        }

        // 3. Format and Set Date
        try {
            Instant instant = Instant.parse(query.getDateCreated());
            LocalDate localDate = instant.atZone(ZoneId.systemDefault()).toLocalDate();
            holder.tvDate.setText(localDate.format(outputFormatter));
        } catch (Exception e) {
            holder.tvDate.setText("Invalid Date");
        }

        // 4. --- UPDATED LOGIC TO SHOW CORRECT NAME ---
        // This will show "Patient ID: ..." for doctors, and "Doctor ID: ..." for patients
        if (Objects.equals(userRole, "Doctor")) {
            holder.tvDoctorName.setText("Patient ID: " + query.getPatientId());
            // TODO: In the future, you can use this ID to look up the patient's name
        } else {
            holder.tvDoctorName.setText("Doctor ID: " + query.getDoctorId());
        }

        // 5. --- ADDED CLICK LISTENER ---
        holder.itemView.setOnClickListener(v -> {
            // Open the new QueryChatActivity
            Intent intent = new Intent(context, QueryChatActivity.class);
            // Pass the ID of the query thread
            intent.putExtra("QUERY_ID", query.getId());
            // Pass the ID of the user opening the chat
            intent.putExtra("LOCAL_USER_ID", localUserId);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return queryList.size();
    }

    static class QueryViewHolder extends RecyclerView.ViewHolder {
        Chip tvStatus;
        TextView tvDate;
        TextView tvQueryTitle;
        TextView tvDoctorName;

        public QueryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvQueryTitle = itemView.findViewById(R.id.tvQueryTitle);
            tvDoctorName = itemView.findViewById(R.id.tvDoctorName);
        }
    }
}