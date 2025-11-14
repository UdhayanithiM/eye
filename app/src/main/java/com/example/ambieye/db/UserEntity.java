package com.example.ambieye.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class UserEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    // Server sync mapping
    public Integer serverId = null;

    // Login & account info
      // <-- ADDED (your EditProfileActivity expects this)
    public String email = "";
    public String fullName = "";
    public String role = "";
    public String doctor_id_code = "";
    public Integer linkedDoctorId = null;

    public boolean isSynced = false;

    // Personal details
    public String age = "";
    public String gender = "";
    public String dob = "";
    public String fatherName = "";
    public String motherName = "";
    public String address = "";

    // Security questions
    public String securityQuestion1 = "";
    public String securityAnswer1 = "";
    public String securityQuestion2 = "";
    public String securityAnswer2 = "";

    // Profile image (URI stored as string)
    public String profileImageUri = "";
}
