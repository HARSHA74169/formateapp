package com.example.formateapp.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.formateapp.data.AppDatabase
import com.example.formateapp.data.dao.BluetoothDeviceDao
import com.example.formateapp.data.dao.HealthReadingDao
import com.example.formateapp.data.entities.BluetoothDeviceEntity
import com.example.formateapp.data.entities.HealthReading
import kotlinx.coroutines.*
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

private const val TAG = "BluetoothPairingScreen"

object BluetoothGattAttributes {
    val HEART_RATE_SERVICE_UUID: UUID = UUID.fromString("0000180D-0000-1000-8000-00805f9b34fb")
    val HEART_RATE_MEASUREMENT_CHAR_UUID: UUID = UUID.fromString("00002A37-0000-1000-8000-00805f9b34fb")
}

@Composable
fun BluetoothPairingScreenUI(navController: NavController, userId: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = AppDatabase.getDatabase(context)
    val bluetoothDeviceDao = db.bluetoothDeviceDao()
    val healthDao = db.healthReadingDao()

    val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    val bluetoothAdapter = bluetoothManager.adapter
    val bluetoothLeScanner = bluetoothAdapter?.bluetoothLeScanner

    var foundDevices by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var isScanning by remember { mutableStateOf(false) }
    var isConnecting by remember { mutableStateOf(false) }
    var isPermissionGranted by remember { mutableStateOf(false) }

    val scanCallback = remember {
        object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult?) {
                result?.device?.let { device ->
                    val name = device.name ?: "Unknown Device"
                    val address = device.address
                    val newDevice = name to address
                    if (foundDevices.none { it.second == address }) {
                        foundDevices = foundDevices + newDevice
                        Log.d(TAG, "Device found: $name ($address)")
                    }
                }
            }

            override fun onBatchScanResults(results: MutableList<ScanResult>?) {
                results?.forEach { result ->
                    val device = result.device ?: return@forEach
                    val name = device.name ?: "Unknown Device"
                    val address = device.address
                    val newDevice = name to address
                    if (foundDevices.none { it.second == address }) {
                        foundDevices = foundDevices + newDevice
                    }
                }
            }

            override fun onScanFailed(errorCode: Int) {
                Log.e(TAG, "Scan failed with error code: $errorCode")
                Toast.makeText(context, "Scan failed: $errorCode", Toast.LENGTH_LONG).show()
                isScanning = false
            }
        }
    }

    val stopScan = {
        if (isScanning) {
            try {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED
                ) {
                    bluetoothLeScanner?.stopScan(scanCallback)
                } else {
                    Log.w(TAG, "BLUETOOTH_SCAN permission not granted for stopScan on Android S+.")
                }
            } catch (e: SecurityException) {
                Log.e(TAG, "SecurityException on stopScan: ${e.message}")
            } catch (e: IllegalStateException) {
                Log.e(TAG, "IllegalStateException on stopScan: ${e.message}")
            }
            isScanning = false
            Log.d(TAG, "Scan stopped.")
        }
    }

    val startScan: () -> Unit = {
        if (!isPermissionGranted) {
            Toast.makeText(context, "Bluetooth permissions required to scan.", Toast.LENGTH_LONG).show()
        } else if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
            Toast.makeText(context, "Bluetooth is not enabled.", Toast.LENGTH_LONG).show()
        } else {
            foundDevices = emptyList()
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED
                ) {
                    Log.e(TAG, "BLUETOOTH_SCAN permission missing for startScan.")
                    Toast.makeText(context, "Bluetooth Scan permission missing.", Toast.LENGTH_LONG).show()
                    isPermissionGranted = false
                } else {
                    bluetoothLeScanner?.startScan(scanCallback)
                    isScanning = true
                    Log.d(TAG, "Scan started.")
                    Handler(Looper.getMainLooper()).postDelayed({
                        stopScan()
                    }, 15_000L) // 15 seconds scan timeout
                }
            } catch (e: SecurityException) {
                Log.e(TAG, "SecurityException on startScan: ${e.message}")
                Toast.makeText(context, "Bluetooth permission issue, cannot scan.", Toast.LENGTH_LONG).show()
                isPermissionGranted = false
            } catch (e: IllegalStateException) {
                Log.e(TAG, "IllegalStateException on startScan: ${e.message}")
                Toast.makeText(context, "Could not start scan. Is Bluetooth on?", Toast.LENGTH_LONG).show()
            }
        }
    }

    val requiredPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    } else {
        arrayOf(
            Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_ADMIN,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        isPermissionGranted = permissions.values.all { it }
        if (isPermissionGranted) {
            Log.d(TAG, "All permissions granted.")
            startScan()
        } else {
            Log.w(TAG, "Not all permissions granted.")
            Toast.makeText(context, "Bluetooth permissions are required to use this feature.", Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(Unit) {
        val missingPermissions = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missingPermissions.isNotEmpty()) {
            Log.d(TAG, "Requesting missing permissions: ${missingPermissions.joinToString()}")
            permissionLauncher.launch(requiredPermissions)
        } else {
            Log.d(TAG, "All permissions already granted.")
            isPermissionGranted = true
            startScan()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            Log.d(TAG, "DisposableEffect: onDispose called.")
            stopScan()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("🔗 Bluetooth Pairing", fontSize = 24.sp, modifier = Modifier.padding(bottom = 16.dp))

        Button(
            onClick = {
                if (isPermissionGranted) {
                    startScan()
                } else {
                    permissionLauncher.launch(requiredPermissions)
                }
            },
            enabled = !isScanning && !isConnecting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isScanning) "Scanning..." else if (isConnecting) "Connecting..." else "Scan Devices")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isConnecting) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(vertical = 8.dp)
            )
        }

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(foundDevices, key = { it.second }) { (name, address) ->
                val deviceInfo = "$name ($address)"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable(enabled = !isConnecting) {
                            handleDeviceClick(
                                context = context,
                                bluetoothAdapter = bluetoothAdapter,
                                name = name,
                                address = address,
                                userId = userId,
                                bluetoothDeviceDao = bluetoothDeviceDao,
                                healthDao = healthDao,
                                scope = scope,
                                navController = navController,
                                deviceInfo = deviceInfo,
                                onConnectingChange = { isConnecting = it },
                                stopScan = stopScan
                            )
                        }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = name, style = MaterialTheme.typography.h6)
                        Text(text = address, style = MaterialTheme.typography.body2)
                    }
                }
            }
        }

        if (!isScanning && foundDevices.isEmpty() && isPermissionGranted && !isConnecting) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "No devices found. Ensure Bluetooth is enabled and devices are discoverable.",
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

private fun handleDeviceClick(
    context: Context,
    bluetoothAdapter: BluetoothAdapter?,
    name: String,
    address: String,
    userId: Int,
    bluetoothDeviceDao: BluetoothDeviceDao,
    healthDao: HealthReadingDao,
    scope: CoroutineScope,
    navController: NavController,
    deviceInfo: String,
    onConnectingChange: (Boolean) -> Unit,
    stopScan: () -> Unit
) {
    if (bluetoothAdapter == null) {
        Toast.makeText(context, "Bluetooth adapter not available", Toast.LENGTH_SHORT).show()
        return
    }

    val device = bluetoothAdapter.getRemoteDevice(address)
    Log.d(TAG, "Attempting to connect to: $name ($address)")
    onConnectingChange(true)
    stopScan()

    scope.launch {
        val success = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
            ) {
                Log.e(TAG, "BLUETOOTH_CONNECT permission missing")
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Bluetooth Connect permission missing", Toast.LENGTH_LONG).show()
                }
                false
            } else {
                withContext(Dispatchers.IO) {
                    bluetoothDeviceDao.insertDevice(
                        BluetoothDeviceEntity(name = name, macAddress = address, userId = userId)
                    )
                    connectAndReadSmartwatchData(
                        context = context,
                        device = device,
                        userId = userId,
                        healthDao = healthDao
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Connection error: ${e.message}", e)
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Connection failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
            false
        } finally {
            onConnectingChange(false)
        }

        if (success) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "$name paired successfully!", Toast.LENGTH_SHORT).show()
                navController.navigate("dashboard/$userId/$deviceInfo") {
                    popUpTo("bluetooth_pairing/$userId") { inclusive = true }
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
private suspend fun connectAndReadSmartwatchData(
    context: Context,
    device: BluetoothDevice,
    userId: Int,
    healthDao: HealthReadingDao
): Boolean = suspendCoroutine { continuation ->
    var gattInstance: BluetoothGatt? = null
    val hasResumed = AtomicBoolean(false)

    fun resumeOnce(success: Boolean) {
        if (hasResumed.compareAndSet(false, true)) {
            if (continuation.context.isActive) {
                continuation.resume(success)
            } else {
                Log.w(TAG, "Continuation for ${device.address} not active, not resuming.")
            }
        }
    }

    fun closeGatt() {
        try {
            gattInstance?.close()
            Log.d(TAG, "GATT instance closed for ${device.address}.")
        } catch (e: Exception) {
            Log.e(TAG, "Exception on gatt.close() for ${device.address}: ${e.message}")
        }
    }

    val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            gattInstance = gatt
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                if (status == BluetoothGatt.GATT_SUCCESS) {
                    Log.i(TAG, "Successfully connected to GATT server on ${device.address}. Discovering services.")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
                    ) {
                        Log.e(TAG, "BLUETOOTH_CONNECT permission missing for discoverServices on ${device.address}.")
                        resumeOnce(false)
                        closeGatt()
                        return
                    }
                    if (!gatt.discoverServices()) {
                        Log.e(TAG, "discoverServices() failed to initiate for ${device.address}")
                        resumeOnce(false)
                        closeGatt()
                    }
                } else {
                    Log.w(TAG, "Connection attempt failed for ${device.address} with status: $status (newState: CONNECTED)")
                    resumeOnce(false)
                    closeGatt()
                }
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                Log.i(TAG, "Disconnected from GATT server on ${device.address}. Status: $status")
                resumeOnce(false)
                closeGatt()
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                Log.w(TAG, "Service discovery failed for ${device.address} with status: $status")
                resumeOnce(false)
                gatt.disconnect()
                return
            }

            Log.i(TAG, "Services discovered successfully for ${device.address}.")
            val heartRateService = gatt.getService(BluetoothGattAttributes.HEART_RATE_SERVICE_UUID)
            if (heartRateService == null) {
                Log.w(TAG, "Heart Rate Service not found on ${device.address}.")
                resumeOnce(false)
                gatt.disconnect()
                return
            }

            val heartRateChar = heartRateService.getCharacteristic(BluetoothGattAttributes.HEART_RATE_MEASUREMENT_CHAR_UUID)
            if (heartRateChar == null) {
                Log.w(TAG, "Heart Rate Measurement Characteristic not found on ${device.address}.")
                resumeOnce(false)
                gatt.disconnect()
                return
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
            ) {
                Log.e(TAG, "BLUETOOTH_CONNECT permission missing for readCharacteristic on ${device.address}.")
                resumeOnce(false)
                gatt.disconnect()
                return
            }

            if (!gatt.readCharacteristic(heartRateChar)) {
                Log.e(TAG, "readCharacteristic failed to initiate for ${heartRateChar.uuid} on ${device.address}")
                resumeOnce(false)
                gatt.disconnect()
            } else {
                Log.d(TAG, "Successfully initiated read for Heart Rate Characteristic on ${device.address}.")
            }
        }

        override fun onCharacteristicRead(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            status: Int
        ) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                Log.e(TAG, "Characteristic read failed for ${characteristic.uuid} on ${device.address} with status: $status")
                resumeOnce(false)
                gatt.disconnect()
                return
            }

            val value = characteristic.value
            Log.d(TAG, "Characteristic read: ${characteristic.uuid}, Value: ${value?.joinToString(", ")} from ${device.address}")

            if (characteristic.uuid != BluetoothGattAttributes.HEART_RATE_MEASUREMENT_CHAR_UUID) {
                Log.w(TAG, "Read successful for ${device.address}, but not the expected heart rate characteristic: ${characteristic.uuid}")
                resumeOnce(false)
                gatt.disconnect()
                return
            }

            val heartRate = if (value != null) {
                val flags = value[0].toInt()
                if (flags and 0x01 == 0) {
                    if (value.size >= 2) value[1].toInt() and 0xFF else 0
                } else {
                    if (value.size >= 3) ((value[2].toInt() and 0xFF) shl 8) or (value[1].toInt() and 0xFF) else 0
                }
            } else {
                Log.w(TAG, "Heart rate characteristic value is null or empty for ${device.address}. Using default 70.")
                70
            }
            Log.i(TAG, "Parsed Heart Rate: $heartRate for ${device.address}")

            val spo2Value = 98
            val stepsValue = 1200
            val sleepHoursValue = 7.2f
            val currentLatitude = 17.3850
            val currentLongitude = 78.4867

            val alertMessageText = if (heartRate > 100) "High Heart Rate" else "Normal"
            val shouldAlert = (heartRate > 140 || spo2Value < 90 || stepsValue >= 10_000)

            val reading = HealthReading(
                userId = userId,
                heartRate = heartRate,
                spo2 = spo2Value,
                steps = stepsValue,
                sleepHours = sleepHoursValue,
                alertMessage = alertMessageText,
                latitude = currentLatitude,
                longitude = currentLongitude,
                timestamp = System.currentTimeMillis(),
                alertTriggered = shouldAlert
            )

            CoroutineScope(Dispatchers.IO).launch {
                var dbSuccess = false
                try {
                    healthDao.insertReading(reading)
                    Log.d(TAG, "Health reading inserted into DB for ${device.address}.")
                    dbSuccess = true
                } catch (e: Exception) {
                    Log.e(TAG, "Error inserting health reading for ${device.address}", e)
                } finally {
                    resumeOnce(dbSuccess)
                    gatt.disconnect()
                }
            }
        }

        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            Log.d(TAG, "onCharacteristicChanged for ${device.address}: ${characteristic.uuid}, Value: ${characteristic.value?.joinToString()}")
        }
    }

    Log.d(TAG, "Attempting to connect GATT to device: ${device.address} (name: ${device.name})")

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
    ) {
        Log.e(TAG, "BLUETOOTH_CONNECT permission missing before calling connectGatt for ${device.address}")
        resumeOnce(false)
        return@suspendCoroutine
    }

    try {
        gattInstance = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
        } else {
            @Suppress("DEPRECATION")
            device.connectGatt(context, false, gattCallback)
        }

        if (gattInstance == null) {
            Log.e(TAG, "connectGatt returned null for ${device.address}. Connection initiation failed.")
            resumeOnce(false)
        } else {
            Log.d(TAG, "connectGatt call succeeded for ${device.address}, waiting for onConnectionStateChange.")
        }
    } catch (e: SecurityException) {
        Log.e(TAG, "SecurityException on device.connectGatt for ${device.address}: ${e.message}")
        resumeOnce(false)
    } catch (e: Exception) {
        Log.e(TAG, "Exception on device.connectGatt for ${device.address}: ${e.message}", e)
        resumeOnce(false)
    }
}