package com.example.formateapp.repository

import com.example.formateapp.data.AppDatabase
import com.example.formateapp.data.entities.EmergencyContact
import com.example.formateapp.data.entities.HealthReading
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HealthRepository(
    private val db: AppDatabase
) {
    private val healthReadingDao = db.healthReadingDao()
    private val emergencyContactDao = db.emergencyContactDao()

    // Insert new health reading
    suspend fun insertReading(reading: HealthReading) {
        withContext(Dispatchers.IO) {
            healthReadingDao.insertReading(reading)
        }
    }

    // Get all health readings for a specific user
    suspend fun getReadingsForUser(userId: Int): List<HealthReading> {
        return withContext(Dispatchers.IO) {
            healthReadingDao.getAllReadings(userId)
        }
    }

    // ✅ FIX: Add userId parameter
    suspend fun getEmergencyContacts(userId: Int): List<EmergencyContact> {
        return withContext(Dispatchers.IO) {
            emergencyContactDao.getAllContacts(userId)
        }
    }

    // Insert emergency contact
    suspend fun insertEmergencyContact(contact: EmergencyContact) {
        withContext(Dispatchers.IO) {
            emergencyContactDao.insertContact(contact)
        }
    }

    // Delete emergency contact
    suspend fun deleteEmergencyContact(contact: EmergencyContact) {
        withContext(Dispatchers.IO) {
            emergencyContactDao.deleteContact(contact)
        }
    }
}
