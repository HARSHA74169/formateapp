package com.example.formateapp.ui.utils

import android.content.Context
import androidx.work.*
import com.example.formateapp.ui.worker.HealthMonitorWorker
import java.util.concurrent.TimeUnit

fun startPeriodicHealthMonitoring(context: Context, userId: Int) {
    val workManager = WorkManager.getInstance(context)

    val data = workDataOf("userId" to userId)

    val periodicRequest = PeriodicWorkRequestBuilder<HealthMonitorWorker>(15, TimeUnit.MINUTES)
        .setInputData(data)
        .build()

    workManager.enqueueUniquePeriodicWork(
        "healthMonitorWork",
        ExistingPeriodicWorkPolicy.UPDATE,
        periodicRequest
    )
}
