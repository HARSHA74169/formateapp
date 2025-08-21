package com.example.formateapp.ui.screens

fun isHealthEmergency(heartRate: Int, spo2: Int, steps: Int): Boolean {
    return heartRate > 140 || spo2 < 90 || steps >= 4000
}
