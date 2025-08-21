package com.example.formateapp.data.dao

import androidx.room.*
import com.example.formateapp.data.entities.SmartwatchReading
import kotlinx.coroutines.flow.Flow

@Dao
interface SmartwatchReadingDao {

    @Insert
    suspend fun insertReading(reading: SmartwatchReading)

    @Query("SELECT * FROM smartwatch_readings WHERE userId = :userId ORDER BY timestamp DESC LIMIT 1")
    fun getLatestReading(userId: Int): Flow<SmartwatchReading?>
}
