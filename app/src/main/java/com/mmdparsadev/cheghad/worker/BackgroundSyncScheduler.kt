package com.mmdparsadev.cheghad.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object BackgroundSyncScheduler {
    const val UNIQUE_WORK_NAME = "CurrencySync"
    const val MIN_BACKGROUND_MINUTES = 15

    fun syncSchedule(
        context: Context,
        enabled: Boolean,
        intervalMinutes: Int,
        replaceExisting: Boolean = false
    ) {
        try {
            val workManager = WorkManager.getInstance(context.applicationContext)
            if (!enabled) {
                workManager.cancelUniqueWork(UNIQUE_WORK_NAME)
                return
            }

            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val syncRequest = PeriodicWorkRequestBuilder<CurrencySyncWorker>(
                intervalMinutes.coerceAtLeast(MIN_BACKGROUND_MINUTES).toLong(),
                TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .build()

            val policy = if (replaceExisting) {
                ExistingPeriodicWorkPolicy.UPDATE
            } else {
                ExistingPeriodicWorkPolicy.KEEP
            }
            workManager.enqueueUniquePeriodicWork(UNIQUE_WORK_NAME, policy, syncRequest)
        } catch (_: Exception) {
        }
    }
}
