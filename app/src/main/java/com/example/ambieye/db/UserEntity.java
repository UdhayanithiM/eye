package com.example.ambieye.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class UserEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String email;
    public String fullName;
    public String hashedPassword; // We will store the hash locally
    public String role; // "Patient" or "Doctor"

    // --- RENAMED FOR CONSISTENCY ---
    public String doctor_id_code; // For doctors (was doctorIdCode)
    public Integer linkedDoctorId; // For patients

    public String age; // From your original file
    public String gender; // From your original file

    // This links to the server's ID
    public Integer serverId;

    public boolean isSynced; // Important for offline sync

    // --- ADD FIELDS FOR SECURITY QUESTIONS ---
    public String securityQuestion1;
    public String securityAnswer1;
    public String securityQuestion2;
    public String securityAnswer2;
    // --- END OF ADD ---
}