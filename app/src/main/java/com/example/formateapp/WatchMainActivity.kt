package com.example.formateappwatch

import android.app.Activity
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.NodeClient
import com.google.android.gms.wearable.Wearable
import org.json.JSONObject


class WatchMainActivity : Activity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var heartRate: Int = 0
    private var steps: Int = 0

    private val handler = Handler(Looper.getMainLooper())
    private val sendInterval = 5000L // 5 seconds
    private var isSending = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        registerSensors()

        startSendingHealthData()
    }

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
        stopSendingHealthData()
    }

    private fun registerSensors() {
        sensorManager.getDefaultSensor(Sensor.TYPE_HEART_RATE)?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            when (it.sensor.type) {
                Sensor.TYPE_HEART_RATE -> heartRate = it.values[0].toInt()
                Sensor.TYPE_STEP_COUNTER -> steps = it.values[0].toInt()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No action needed
    }

    private fun startSendingHealthData() {
        isSending = true
        handler.post(sendRunnable)
    }

    private fun stopSendingHealthData() {
        isSending = false
        handler.removeCallbacks(sendRunnable)
    }

    private val sendRunnable = object : Runnable {
        override fun run() {
            if (!isSending) return
            sendDataToPhone()
            handler.postDelayed(this, sendInterval)
        }
    }

    private fun sendDataToPhone() {
        val json = JSONObject().apply {
            put("heartRate", heartRate)
            put("steps", steps)
            put("bloodOxygen", 97)
            put("sleepHours", 6.0)
            put("alertMessage", if (heartRate > 100) "High HR" else "Normal")
            put("latitude", 17.385)
            put("longitude", 78.4867)
        }

        Thread {
            try {
                val nodeClient: NodeClient = Wearable.getNodeClient(this)
                val nodes = Tasks.await(nodeClient.connectedNodes)
                val messageClient: MessageClient = Wearable.getMessageClient(this)

                for (node in nodes) {
                    messageClient.sendMessage(node.id, "/health_data", json.toString().toByteArray())
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }
}
