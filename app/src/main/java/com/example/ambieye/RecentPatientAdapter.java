package com.example.ambieye;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

// 1. Import the new PatientInfoResponse model
import com.example.ambieye.api.model.PatientInfoResponse;

import java.util.List;

// 2. Change the class to use PatientInfoResponse
public class RecentPatientAdapter extends RecyclerView.Adapter<RecentPatientAdapter.PatientViewHolder> {

    private List<PatientInfoResponse> patientList;
    private Context context;
    private String doctorEmail; // We can keep this if needed, or remove it.

    // 3. Change the constructor to accept List<PatientInfoResponse>
    public RecentPatientAdapter(Context context, List<PatientInfoResponse> patientList, String email) {
        this.context = context;
        this.patientList = patientList;
        this.doctorEmail = email;
    }

    @NonNull
    @Override
    public PatientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_recent_patient, parent, false);
        return new PatientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PatientViewHolder holder, int position) {
        // 4. Get the patient as a PatientInfoResponse
        PatientInfoResponse patient = patientList.get(position);

        // 5. Use the methods from PatientInfoResponse (they match your schemas.py)
        holder.patientName.setText(patient.getFullName());
        // You can also add age/gender to your layout and set them here:
        // holder.patientAge.setText(String.valueOf(patient.getAge()));
        // holder.patientGender.setText(patient.getGender());


        holder.itemView.setOnClickListener(v -> {
            // 6. Pass the SERVER ID to the details activity
            Intent intent = new Intent(context, PatientDetailsActivity.class);
            // IMPORTANT: We pass the server ID, not the local one
            intent.putExtra("SERVER_PATIENT_ID", patient.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return patientList.size();
    }

    static class PatientViewHolder extends RecyclerView.ViewHolder {
        TextView patientName;
        // TextView patientAge; // Add these if they are in your layout
        // TextView patientGender; // Add these if they are in your layout

        public PatientViewHolder(@NonNull View itemView) {
            super(itemView);
            patientName = itemView.findViewById(R.id.patientName);
            // patientAge = itemView.findViewById(R.id.patientAge);
            // patientGender = itemView.findViewById(R.id.patientGender);
        }
    }
}