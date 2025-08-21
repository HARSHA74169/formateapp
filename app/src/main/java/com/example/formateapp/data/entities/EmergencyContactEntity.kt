package com.example.formateapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emergency_contact")
data class EmergencyContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val contactName: String,
    val phoneNumber: String
)

// Extension to convert Entity → Domain
fun EmergencyContactEntity.toDomain(): EmergencyContact {
    return EmergencyContact(
        id = this.id,
        userId = this.userId,
        contactName = this.contactName,
        phoneNumber = this.phoneNumber
    )
}


// Extension for list conversion
fun List<EmergencyContactEntity>.toDomainList(): List<EmergencyContact> {
    return this.map { it.toDomain() }
}
