package com.mmdparsadev.cheghad.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mmdparsadev.cheghad.data.api.ApiClient
import com.mmdparsadev.cheghad.data.api.NetworkProxyManager
import com.mmdparsadev.cheghad.data.database.AppDatabase
import com.mmdparsadev.cheghad.data.repository.CurrencyRepository
import com.mmdparsadev.cheghad.data.repository.NetworkResult
import com.mmdparsadev.cheghad.data.repository.SettingsRepository
import com.mmdparsadev.cheghad.notifications.LivePriceNotificationManager
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first

class LiveCurrencyNotificationWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        NetworkProxyManager.ensureInitialized(applicationContext)
        return try {
            val settings = SettingsRepository(applicationContext).settingsFlow.first()
            if (!settings.liveNotificationEnabled) {
                LivePriceNotificationManager.cancel(applicationContext)
                LivePriceNotificationManager.syncSchedule(applicationContext, settings)
                return Result.success()
            }

            val database = AppDatabase.getDatabase(applicationContext)
            val repository = CurrencyRepository(ApiClient.CheghadApiService, database.currencyDao())

            when (val networkResult = repository.fetchLivePrices()) {
                is NetworkResult.Success -> {
                    LivePriceNotificationManager.showOrUpdate(
                        applicationContext,
                        networkResult.data,
                        settings
                    )
                    if (networkResult.isFresh) Result.success() else Result.retry()
                }

                is NetworkResult.Error -> Result.retry()
            }
        } catch (_: Exception) {
            currentCoroutineContext().ensureActive()
            Result.failure()
        }
    }
}
