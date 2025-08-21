package com.example.formateapp.repository

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.OxygenSaturationRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant

object HealthConnectHelper {

    suspend fun readLatestHeartRate(context: Context): List<HeartRateRecord> {
        val client = HealthConnectClient.getOrCreate(context)
        val response = client.readRecords(
            ReadRecordsRequest(
                HeartRateRecord::class,
                TimeRangeFilter.between(
                    Instant.now().minusSeconds(300),
                    Instant.now()
                )
            )
        )
        return response.records
    }

    suspend fun readLatestSteps(context: Context): List<StepsRecord> {
        val client = HealthConnectClient.getOrCreate(context)
        val response = client.readRecords(
            ReadRecordsRequest(
                StepsRecord::class,
                TimeRangeFilter.between(
                    Instant.now().minusSeconds(300),
                    Instant.now()
                )
            )
        )
        return response.records
    }

    suspend fun readLatestSpo2(context: Context): List<OxygenSaturationRecord> {
        val client = HealthConnectClient.getOrCreate(context)
        val response = client.readRecords(
            ReadRecordsRequest(
                OxygenSaturationRecord::class,
                TimeRangeFilter.between(
                    Instant.now().minusSeconds(300),
                    Instant.now()
                )
            )
        )
        return response.records
    }
}
