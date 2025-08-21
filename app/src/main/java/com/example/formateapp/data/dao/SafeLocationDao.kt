package com.example.formateapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.formateapp.data.entities.SafeLocation
import kotlinx.coroutines.flow.Flow

@Dao
interface SafeLocationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafeLocation(location: SafeLocation)

    @Query("SELECT * FROM safe_locations WHERE userId = :userId")
    fun getSafeLocations(userId: Int): Flow<List<SafeLocation>>   // ✅ per user

    @Query("DELETE FROM safe_locations WHERE id = :locationId")
    suspend fun deleteSafeLocation(locationId: Int)
}

