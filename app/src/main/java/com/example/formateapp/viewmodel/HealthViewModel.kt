package com.example.formateapp.viewmodel

import android.app.Application
import android.telephony.SmsManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.formateapp.data.entities.HealthReading
import com.example.formateapp.repository.HealthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HealthViewModel @Inject constructor(
    app: Application,
    private val repository: HealthRepository
) : AndroidViewModel(app) {

    fun storeReading(
        userId: Int,
        heartRate: Int,
        spo2: Int,
        steps: Int,
        sleepHours: Float,
        lat: Double,
        lng: Double
    ) {
        viewModelScope.launch {
            val isEmergency = heartRate > 140 || spo2 < 90 || steps >= 4000
            val alertMessage = when {
                heartRate > 140 -> "High Heart Rate"
                spo2 < 90 -> "Low SpO₂"
                steps >= 4000 -> "Too many steps"
                else -> "Normal"
            }

            val reading = HealthReading(
                userId = userId,
                heartRate = heartRate,
                spo2 = spo2,
                steps = steps,
                sleepHours = sleepHours,
                latitude = lat,
                longitude = lng,
                timestamp = System.currentTimeMillis(),
                alertMessage = alertMessage,
                alertTriggered = isEmergency
            )
            repository.insertReading(reading)
            if (isEmergency) sendEmergencyAlerts(reading)
        }
    }

    private suspend fun sendEmergencyAlerts(reading: HealthReading) {
        val contacts = repository.getEmergencyContacts()
        val smsManager = SmsManager.getDefault()
        contacts.forEach {
            val message = """
                🚨 Emergency Alert!
                HR: ${reading.heartRate} bpm | SpO₂: ${reading.spo2}% | Steps: ${reading.steps}
                Location: https://maps.google.com/?q=${reading.latitude},${reading.longitude}
            """.trimIndent()
            smsManager.sendTextMessage(it.phoneNumber, null, message, null, null)
        }
    }
}

