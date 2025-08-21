package com.example.formateapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.formateapp.data.AppDatabase
import com.example.formateapp.data.entities.SafeLocation
import kotlinx.coroutines.launch

@Composable
fun SafeLocationScreen(userId: Int) {
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)
    val safeLocationDao = db.safeLocationDao()
    val coroutineScope = rememberCoroutineScope()

    var locationName by remember { mutableStateOf("") }
    var locationLat by remember { mutableStateOf("") }
    var locationLong by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {
        TextField(
            value = locationName,
            onValueChange = { locationName = it },
            label = { Text("Location Name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = locationLat,
            onValueChange = { locationLat = it },
            label = { Text("Latitude") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = locationLong,
            onValueChange = { locationLong = it },
            label = { Text("Longitude") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                coroutineScope.launch {
                    if (locationName.isNotBlank() && locationLat.isNotBlank() && locationLong.isNotBlank()) {
                        val location = SafeLocation(
                            Name = locationName,  // ✅ lowercase for consistency
                            latitude = locationLat.toDoubleOrNull() ?: 0.0,
                            longitude = locationLong.toDoubleOrNull() ?: 0.0,
                            userId = userId        // ✅ match entity field
                        )
                        safeLocationDao.insertSafeLocation(location)
                        Toast.makeText(context, "Location Saved", Toast.LENGTH_SHORT).show()

                        // Clear fields
                        locationName = ""
                        locationLat = ""
                        locationLong = ""
                    } else {
                        Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Safe Location")
        }
    }
}
