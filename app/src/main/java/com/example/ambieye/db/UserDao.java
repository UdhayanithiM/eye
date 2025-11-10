// In file: db/UserDao.java
package com.example.ambieye.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update; // <-- 1. ADD THIS IMPORT

import java.util.List;

@Dao
public interface UserDao {

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    UserEntity findByEmail(String email);

    @Insert
    void insert(UserEntity user);

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    UserEntity findById(int userId);

    @Query("SELECT * FROM users WHERE linkedDoctorId = :doctorId ORDER BY fullName")
    List<UserEntity> getPatientsForDoctor(int doctorId);

    // --- 2. ADD THIS METHOD ---
    @Update
    void update(UserEntity user);
    // --- END OF ADD ---
}