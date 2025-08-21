package com.example.formateapp.data.dao

import androidx.room.*
import com.example.formateapp.data.entities.BluetoothDeviceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BluetoothDeviceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: BluetoothDeviceEntity)

    @Query("SELECT * FROM bluetooth_devices WHERE userId = :userId")
    fun getDevicesByUser(userId: Int): Flow<List<BluetoothDeviceEntity>>

    @Delete
    suspend fun deleteDevice(device: BluetoothDeviceEntity)
}
