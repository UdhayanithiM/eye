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
import com.google.android.material.chip.Chip; // <-- IMPORTANT

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

// This is the NEW adapter that replaces RecentQueriesAdapter
public class QueryListAdapter extends RecyclerView.Adapter<QueryListAdapter.QueryViewHolder> {

    private List<QueryResponse> queryList;
    private Context context;
    private DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public QueryListAdapter(Context context, List<QueryResponse> queryList) {
        this.context = context;
        this.queryList = queryList;
    }

    @NonNull
    @Override
    public QueryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Use the CORRECT layout file from your project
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
            // Set to Pending style (e.g., Orange)
            // Assumes you have a @style/Widget.Ambieye.Chip.Status.Warning
            holder.tvStatus.setChipBackgroundColorResource(R.color.state_warning_container);
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.state_warning));
        } else {
            // Set to Answered style (e.g., Green)
            // Assumes you have a @style/Widget.Ambieye.Chip.Status.Success
            holder.tvStatus.setChipBackgroundColorResource(R.color.state_success_container);
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.state_success));
        }

        // 3. Format and Set Date
        try {
            // Parse the ISO 8601 date string from the server
            Instant instant = Instant.parse(query.getDateCreated());
            LocalDate localDate = instant.atZone(ZoneId.systemDefault()).toLocalDate();
            holder.tvDate.setText(localDate.format(outputFormatter));
        } catch (Exception e) {
            holder.tvDate.setText("Invalid Date");
        }

        // 4. Set Doctor/Patient Name
        // TODO: This part needs your UserEntity to get the name from the ID
        // For now, we'll just show the ID
        holder.tvDoctorName.setText("Doctor ID: " + query.getDoctorId());


        // 5. Set Click Listener to open the chat
        holder.itemView.setOnClickListener(v -> {
            // TODO: Create a new 'QueryChatActivity.java'
            // Intent intent = new Intent(context, QueryChatActivity.class);
            // intent.putExtra("QUERY_ID", query.getId());
            // context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return queryList.size();
    }

    // This ViewHolder matches item_query.xml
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