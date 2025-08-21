package com.example.formateapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "safe_locations")
data class SafeLocation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val Name: String,
    val latitude: Double,
    val longitude: Double,
    val userId: Int
)
