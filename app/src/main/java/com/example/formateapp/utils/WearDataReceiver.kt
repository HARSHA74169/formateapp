package com.example.formateapp.utils

import android.content.Context
import com.example.formateapp.data.AppDatabase
import com.example.formateapp.data.entities.HealthReading
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject

fun startWearDataListener(context: Context, userId: Int) {
    Wearable.getMessageClient(context).addListener(object : MessageClient.OnMessageReceivedListener {
        override fun onMessageReceived(messageEvent: MessageEvent) {
            if (messageEvent.path == "/health_data") {
                val json = JSONObject(String(messageEvent.data))

                val heartRate = json.getInt("heartRate")
                val steps = json.getInt("steps")
                val spo2 = json.getInt("bloodOxygen")

                val reading = HealthReading(
                    userId = userId,
                    heartRate = heartRate,
                    steps = steps,
                    spo2 = spo2,
                    sleepHours = json.getDouble("sleepHours").toFloat(),
                    alertMessage = json.getString("alertMessage"),
                    latitude = json.getDouble("latitude"),
                    longitude = json.getDouble("longitude"),
                    timestamp = System.currentTimeMillis(),
                    alertTriggered = (heartRate > 140 || spo2 < 90 || steps >= 4000)
                )

                CoroutineScope(Dispatchers.IO).launch {
                    AppDatabase.getDatabase(context).healthReadingDao().insertReading(reading)
                }
            }
        }
    })
}
