package com.example.ambieye;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ambieye.db.UserEntity;

import java.util.ArrayList;
import java.util.List;

public class PatientListAdapter extends RecyclerView.Adapter<PatientListAdapter.PatientViewHolder> implements Filterable {

    private List<UserEntity> patientList = new ArrayList<>();
    private List<UserEntity> patientListFull = new ArrayList<>();
    private Context context;

    public PatientListAdapter(Context context, List<UserEntity> patientList) {
        this.context = context;
        this.patientList.addAll(patientList);
        this.patientListFull.addAll(patientList);
    }

    @NonNull
    @Override
    public PatientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_item_patient, parent, false);
        return new PatientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PatientViewHolder holder, int position) {
        UserEntity patient = patientList.get(position);

        holder.patientName.setText(patient.fullName);
        holder.patientEmail.setText(patient.email);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, PatientDetailsActivity.class);
            intent.putExtra("LOCAL_PATIENT_ID", patient.id);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return patientList.size();
    }

    // --- ADD THIS METHOD TO UPDATE THE LIST SAFELY ---
    public void updateData(List<UserEntity> newPatientList) {
        patientList.clear();
        patientList.addAll(newPatientList);
        patientListFull.clear();
        patientListFull.addAll(newPatientList);
        notifyDataSetChanged();
    }
    // --- END OF ADD ---

    @Override
    public Filter getFilter() {
        return patientFilter;
    }

    private Filter patientFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<UserEntity> filteredList = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(patientListFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (UserEntity item : patientListFull) {
                    if (item.fullName.toLowerCase().contains(filterPattern)) {
                        filteredList.add(item);
                    }
                }
            }
            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            patientList.clear();
            patientList.addAll((List<UserEntity>) results.values);
            notifyDataSetChanged();
        }
    };

    static class PatientViewHolder extends RecyclerView.ViewHolder {
        TextView patientName, patientEmail;

        public PatientViewHolder(@NonNull View itemView) {
            super(itemView);
            patientName = itemView.findViewById(R.id.patientName);
            patientEmail = itemView.findViewById(R.id.patientEmail);
        }
    }
}