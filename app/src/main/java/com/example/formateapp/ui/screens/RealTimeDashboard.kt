package com.example.formateapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.formateapp.data.AppDatabase
import com.example.formateapp.data.entities.HealthReading
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.formateapp.ui.screens.EmergencyContactsScreen


@Composable
fun RealTimeDashboard(navController: NavController, userId: Int, deviceInfo: String) {
    var selectedTab by remember { mutableStateOf(0) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text("Monitoring", modifier = Modifier.padding(16.dp))
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text("Emergency", modifier = Modifier.padding(16.dp))
            }
        }

        when (selectedTab) {
            0 -> MonitoringTab(userId, deviceInfo)
            1 -> EmergencyTab()
        }
    }
}

@Composable
fun MonitoringTab(userId: Int, deviceInfo: String) {
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)
    val healthDao = db.healthReadingDao()
    val coroutineScope = rememberCoroutineScope()

    var latestReading by remember { mutableStateOf<HealthReading?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            coroutineScope.launch {
                latestReading = healthDao.getLatestReadingForUser(userId)
            }
            delay(5000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("👤 User ID: $userId", style = MaterialTheme.typography.h6)
        Text("⌚ Device: $deviceInfo", style = MaterialTheme.typography.subtitle1)

        Spacer(modifier = Modifier.height(16.dp))

        Text("📊 Health Stats", style = MaterialTheme.typography.h6)
        Divider()
        HealthStatCard("❤️ Heart Rate", "${latestReading?.heartRate ?: "--"} bpm")
        HealthStatCard("🩸 Blood Oxygen", "${latestReading?.spo2 ?: "--"}%")
        HealthStatCard("👣 Steps", "${latestReading?.steps ?: "--"}")
        HealthStatCard("🛌 Sleep", "${latestReading?.sleepHours ?: "--"} hrs")

        Spacer(modifier = Modifier.height(24.dp))

        Text("🚨 Alerts & Location", style = MaterialTheme.typography.h6)
        Divider()
        HealthStatCard("📩 Alert Message", latestReading?.alertMessage ?: "No alerts")
        HealthStatCard("🌐 Latitude", "${latestReading?.latitude ?: "--"}")
        HealthStatCard("🌐 Longitude", "${latestReading?.longitude ?: "--"}")
    }
}

@Composable
fun EmergencyTab() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Emergency Contacts & Safe Locations", style = MaterialTheme.typography.h6)
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { /* TODO: Navigate to Save Emergency Contacts Screen */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Manage Emergency Contacts")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { /* TODO: Navigate to Save Safe Locations Screen */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Manage Safe Locations")
        }
    }
}

@Composable
fun HealthStatCard(title: String, value: String) {
    Card(
        elevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontSize = 14.sp, color = MaterialTheme.colors.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.h6)
        }
    }
}
