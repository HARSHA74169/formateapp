package com.example.formateapp.ui.screens

import android.Manifest
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController

@Composable
fun BluetoothScanScreen(navController: NavController) {
    val context = LocalContext.current
    val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as android.bluetooth.BluetoothManager
    val bluetoothAdapter = bluetoothManager.adapter
    val bluetoothLeScanner = bluetoothAdapter?.bluetoothLeScanner

    var foundDevices by remember { mutableStateOf<List<String>>(emptyList()) }
    var isScanning by remember { mutableStateOf(false) }
    var isPermissionGranted by remember { mutableStateOf(false) }

    val scanCallback = remember {
        object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                val deviceName = result.device.name ?: "Unknown Device"
                val deviceAddress = result.device.address
                val deviceInfo = "$deviceName ($deviceAddress)"
                if (!foundDevices.contains(deviceInfo)) {
                    foundDevices = foundDevices + deviceInfo
                }
            }
        }
    }

    val startScan: (BluetoothLeScanner) -> Unit = { scanner ->
        foundDevices = emptyList()
        scanner.startScan(scanCallback)
        isScanning = true
        Handler(Looper.getMainLooper()).postDelayed({
            scanner.stopScan(scanCallback)
            isScanning = false
        }, 10000)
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
        if (isPermissionGranted && bluetoothLeScanner != null) {
            startScan(bluetoothLeScanner)
        }
    }

    LaunchedEffect(Unit) {
        val missingPermissions = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missingPermissions.isNotEmpty()) {
            permissionLauncher.launch(requiredPermissions)
        } else {
            isPermissionGranted = true
            bluetoothLeScanner?.let { startScan(it) }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (isScanning) {
                bluetoothLeScanner?.stopScan(scanCallback)
                isScanning = false
            }
        }
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        Text("Bluetooth Pairing", fontSize = 24.sp, modifier = Modifier.padding(bottom = 16.dp))

        Button(
            onClick = {
                if (isPermissionGranted && bluetoothLeScanner != null) {
                    startScan(bluetoothLeScanner)
                } else {
                    permissionLauncher.launch(requiredPermissions)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isScanning
        ) {
            Text(if (isScanning) "Scanning..." else "Scan for Devices")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isPermissionGranted) {
            Text("Found Devices:", fontSize = 18.sp)
            LazyColumn(modifier = Modifier.fillMaxHeight()) {
                items(foundDevices) { device ->
                    Text(
                        text = device,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                navController.navigate("dashboard/defaultUserId")
                            }
                            .padding(8.dp)
                    )
                }
            }
        } else {
            Text("Bluetooth permissions not granted.", color = MaterialTheme.colors.error)
        }
    }
}
