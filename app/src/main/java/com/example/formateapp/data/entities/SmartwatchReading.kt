package com.example.formateapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "smartwatch_readings")
data class SmartwatchReading(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val heartRate: Int,
    val spO2: Int,
    val steps: Int,
    val timestamp: Long = System.currentTimeMillis()
)
