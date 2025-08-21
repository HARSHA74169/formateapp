package com.example.formateapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DashboardScreen(deviceInfo: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Welcome, $deviceInfo!",
            style = MaterialTheme.typography.h5,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Vertical scroll to handle overflow content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            StatCard(title = "📩 Message Alert", value = "No Alerts")
            StatCard(title = "👣 Steps", value = "3,245 steps")
            StatCard(title = "🛌 Sleep", value = "6h 45m")
            StatCard(title = "❤️ Heart Rate", value = "78 bpm")
            StatCard(title = "🩸 Blood Oxygen", value = "97% SpO₂")
            StatCard(title = "🏃 Sports Mode", value = "Running")
        }

        Button(
            onClick = { /* TODO: Add navController.navigate if needed */ },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) {
            Text("🔄 Scan Again")
        }
    }
}

@Composable
fun StatCard(title: String, value: String) {
    Card(
        elevation = 8.dp,
        shape = RoundedCornerShape(20.dp),
        backgroundColor = MaterialTheme.colors.surface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.caption,
                color = MaterialTheme.colors.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.h6,
                color = MaterialTheme.colors.onSurface
            )
        }
    }
}
