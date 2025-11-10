// In file: db/UserEntity.java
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

    public String doctorIdCode; // For doctors
    public Integer linkedDoctorId; // For patients

    public String age; // From your original file
    public String gender; // From your original file

    // This links to the server's ID
    public Integer serverId;

    public boolean isSynced; // Important for offline sync
}