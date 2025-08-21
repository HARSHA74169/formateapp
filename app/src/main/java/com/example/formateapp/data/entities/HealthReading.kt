package com.example.formateapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "health_readings")
data class HealthReading(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val timestamp: Long,
    val heartRate: Int,
    val spo2: Int,
    val steps: Int,
    val sleepHours: Float,
    val alertMessage: String,
    val latitude: Double,      // ← Add this
    val longitude: Double,
    val alertTriggered: Boolean,   // ← Add this

)
