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

// 1. Import the new UserEntity
import com.example.ambieye.db.UserEntity;

import java.util.ArrayList;
import java.util.List;

// 2. Change the class to use UserEntity
public class PatientListAdapter extends RecyclerView.Adapter<PatientListAdapter.PatientViewHolder> implements Filterable {

    private List<UserEntity> patientList;
    private List<UserEntity> patientListFull;
    private Context context;

    // 3. Change the constructor to accept List<UserEntity>
    public PatientListAdapter(Context context, List<UserEntity> patientList) {
        this.context = context;
        this.patientList = patientList;
        this.patientListFull = new ArrayList<>(patientList);
    }

    @NonNull
    @Override
    public PatientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_item_patient, parent, false);
        return new PatientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PatientViewHolder holder, int position) {
        // 4. Get the patient as a UserEntity
        UserEntity patient = patientList.get(position);

        // 5. Use the fields from UserEntity
        holder.patientName.setText(patient.fullName); // Use .fullName
        holder.patientEmail.setText(patient.email);

        holder.itemView.setOnClickListener(v -> {
            // 6. Pass the local database ID
            Intent intent = new Intent(context, PatientDetailsActivity.class);
            intent.putExtra("LOCAL_PATIENT_ID", patient.id);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return patientList.size();
    }

    @Override
    public Filter getFilter() {
        return patientFilter;
    }

    private Filter patientFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            // 7. Filter based on UserEntity
            List<UserEntity> filteredList = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(patientListFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (UserEntity item : patientListFull) {
                    // 8. Use .fullName for filtering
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
            // 9. Cast to the correct list type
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