package com.example.formateapp.data.model

import com.example.formateapp.data.entities.EmergencyContactEntity

fun EmergencyContactEntity.toDomain(): EmergencyContact {
    return EmergencyContact(
        id = this.id,
        userId = this.userId,
        contactName = this.contactName,
        phoneNumber = this.phoneNumber
    )
}

fun List<EmergencyContactEntity>.toDomainList(): List<EmergencyContact> {
    return this.map { it.toDomain() }
}
