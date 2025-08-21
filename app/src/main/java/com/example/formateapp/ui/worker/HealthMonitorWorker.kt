package com.example.formateapp.ui.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.formateapp.data.AppDatabase
import com.example.formateapp.data.entities.EmergencyContactEntity

class HealthMonitorWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val db = AppDatabase.getDatabase(context)
        val healthDao = db.healthReadingDao()
        val contactsDao = db.emergencyContactDao()

        val userId = inputData.getInt("userId", 0)

        // ✅ fetch latest health reading
        val latestReading = healthDao.getLatestReadingForUser(userId)

        // ✅ fetch emergency contacts
        val contacts: List<EmergencyContactEntity> = contactsDao.getAllContacts(userId)

        if (latestReading != null) {
            val abnormal = latestReading.heartRate > 130 ||
                    latestReading.spo2 < 90 ||
                    latestReading.steps >= 4000

            if (abnormal) {
                sendAlertToContacts(latestReading.toString(), contacts)
            }
        }

        return Result.success()
    }

    private fun sendAlertToContacts(data: String, contacts: List<EmergencyContactEntity>) {
        for (contact in contacts) {
            Log.d("HealthMonitor", "🚨 Sending alert to ${contact.contactNumber} -> $data")
            // TODO: Implement actual SMS logic
        }
    }
}
