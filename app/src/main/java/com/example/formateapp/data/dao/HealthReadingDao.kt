package com.example.formateapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.OnConflictStrategy
import com.example.formateapp.data.entities.HealthReading

@Dao


interface HealthReadingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReading(reading: HealthReading)

    @Query("SELECT * FROM health_readings WHERE userId = :userId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestReadingForUser(userId: Int): HealthReading?

    @Query("SELECT * FROM health_readings WHERE userId = :userId ORDER BY timestamp DESC")
    suspend fun getAllReadingsForUser(userId: Int): List<HealthReading>

    @Query("SELECT * FROM health_readings WHERE userId = :userId")
    suspend fun getAllReadings(userId: Int): List<HealthReading>



}


