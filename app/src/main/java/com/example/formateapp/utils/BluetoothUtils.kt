import android.bluetooth.BluetoothDevice
import android.content.Context
import com.example.formateapp.data.dao.HealthReadingDao
import com.example.formateapp.data.entities.HealthReading
import kotlinx.coroutines.delay

suspend fun connectAndReadSmartwatchData(
    context: Context,
    device: BluetoothDevice,
    userId: Int,
    healthDao: HealthReadingDao
): Boolean {
    return try {
        // Simulate reading from device (replace this with real BLE logic)
        delay(1000) // simulate BLE read delay

        val heartRate = (60..100).random()
        val spo2 = (90..100).random()
        val steps = (1000..10000).random()

        val reading = HealthReading(
            userId = userId,
            heartRate = heartRate,
            spo2 = spo2,
            steps = steps,
            sleepHours = (4..8).random().toFloat(),
            alertMessage = if (heartRate > 140) "High Heart Rate" else "No alerts",
            latitude = 17.3850,
            longitude = 78.4867,
            timestamp = System.currentTimeMillis(),
            alertTriggered = (heartRate > 140 || spo2 < 90 || steps >= 4000)
        )

        healthDao.insertReading(reading)
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}
