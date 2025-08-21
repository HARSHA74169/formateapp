package com.example.formateapp.bluetooth

import android.bluetooth.*
import android.content.Context
import android.os.Handler
import android.os.Looper
import java.util.*

class BleManager(context: Context, private val onDataReceived: (Int, Int, Int) -> Unit) {

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter = bluetoothManager.adapter
    private var bluetoothGatt: BluetoothGatt? = null

    // Replace with correct UUIDs for your smartwatch!
    private val HEART_RATE_UUID = UUID.fromString("00002a37-0000-1000-8000-00805f9b34fb")
    private val SPO2_UUID = UUID.fromString("00002a5f-0000-1000-8000-00805f9b34fb") // Example
    private val STEP_UUID = UUID.fromString("00002a53-0000-1000-8000-00805f9b34fb") // Example

    private val handler = Handler(Looper.getMainLooper())

    fun connect(context: Context, device: BluetoothDevice) {
        bluetoothGatt = device.connectGatt(context, false, gattCallback)
    }

    private val gattCallback = object : BluetoothGattCallback() {

        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                gatt.discoverServices()
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            enableNotifications(gatt)
        }

        private fun enableNotifications(gatt: BluetoothGatt) {
            val service = gatt.services.firstOrNull()
            service?.characteristics?.forEach { characteristic ->
                gatt.setCharacteristicNotification(characteristic, true)
            }

            // Or schedule manual reads every 5 seconds
            handler.post(object : Runnable {
                override fun run() {
                    val heartRate = readIntValue(gatt, HEART_RATE_UUID)
                    val spo2 = readIntValue(gatt, SPO2_UUID)
                    val steps = readIntValue(gatt, STEP_UUID)
                    onDataReceived(heartRate, spo2, steps)
                    handler.postDelayed(this, 5000)
                }
            })
        }

        private fun readIntValue(gatt: BluetoothGatt, charUUID: UUID): Int {
            val characteristic = gatt.getService(charUUID)?.getCharacteristic(charUUID)
            gatt.readCharacteristic(characteristic)
            return characteristic?.getIntValue(BluetoothGattCharacteristic.FORMAT_UINT8, 0) ?: 0
        }
    }
}
