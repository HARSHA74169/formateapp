package com.example.formateapp.data.dao

import androidx.room.*
import com.example.formateapp.data.entities.EmergencyContactEntity

@Dao
interface EmergencyContactDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: EmergencyContactEntity)

    @Delete
    suspend fun deleteContact(contact: EmergencyContactEntity)

    // ✅ Without userId filter
    @Query("SELECT * FROM emergency_contact WHERE userId = :userId")
    suspend fun getAllContacts(userId: Int): List<EmergencyContactEntity>

}

