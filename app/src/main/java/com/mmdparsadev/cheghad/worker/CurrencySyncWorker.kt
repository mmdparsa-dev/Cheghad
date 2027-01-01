package com.mmdparsadev.cheghad.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mmdparsadev.cheghad.MainActivity
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.api.ApiClient
import com.mmdparsadev.cheghad.data.api.NetworkProxyManager
import com.mmdparsadev.cheghad.data.database.AppDatabase
import com.mmdparsadev.cheghad.data.models.AlarmEntity
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.repository.CurrencyRepository
import com.mmdparsadev.cheghad.data.repository.NetworkResult
import com.mmdparsadev.cheghad.data.repository.dataStore
import com.mmdparsadev.cheghad.utils.formatPriceWithUnit
import com.mmdparsadev.cheghad.widget.updateAllWidgets
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first

class CurrencySyncWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        NetworkProxyManager.ensureInitialized(applicationContext)
        return try {
            val database = AppDatabase.getDatabase(applicationContext)
            val repository = CurrencyRepository(
                ApiClient.CheghadApiService,
                database.currencyDao()
            )

            when (val networkResult = repository.fetchLivePrices()) {
                is NetworkResult.Success -> {
                    if (!networkResult.isFresh) {
                        return Result.retry()
                    }
                    checkAndTriggerAlarms(applicationContext, database, networkResult.data)
                    updateAllWidgets(applicationContext)
                    Result.success()
                }

                is NetworkResult.Error -> Result.retry()
            }
        } catch (_: Exception) {
            currentCoroutineContext().ensureActive()
            Result.failure()
        }
    }

    private suspend fun checkAndTriggerAlarms(
        context: Context,
        database: AppDatabase,
        items: List<CurrencyItem>
    ) {
        val alarmDao = database.alarmDao()
        val activeAlarms = alarmDao.getActiveAlarms()
        val digitType = context.dataStore.data.first()[stringPreferencesKey("digit_type")] ?: "fa"

        for (alarm in activeAlarms) {
            val currentItem = items.find { it.symbol == alarm.symbol } ?: continue
            val currentPrice = currentItem.currentPrice
            if (currentPrice <= 0.0) continue

            val isTriggered = if (alarm.isAbove) {
                currentPrice >= alarm.targetPrice
            } else {
                currentPrice <= alarm.targetPrice
            }

            if (isTriggered) {
                alarmDao.updateAlarm(alarm.copy(isActive = false))
                sendPriceAlarmNotification(context, alarm, currentPrice, digitType)
            }
        }
    }

    private fun sendPriceAlarmNotification(
        context: Context,
        alarm: AlarmEntity,
        currentPrice: Double,
        digitType: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        try {
            val channelId = "price_alerts_channel"
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    channelId,
                    context.getString(R.string.nav_portfolio),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.alerts_subtitle)
                }
                notificationManager.createNotificationChannel(channel)
            }

            val directionText = context.getString(
                if (alarm.isAbove) R.string.alarm_direction_above else R.string.alarm_direction_below
            )
            val targetStr = formatPriceWithUnit(context, alarm.targetPrice, alarm.symbol, digitType)
            val currentStr = formatPriceWithUnit(context, currentPrice, alarm.symbol, digitType)
            val message = context.getString(
                R.string.alarm_triggered_message,
                alarm.title,
                alarm.symbol,
                directionText,
                targetStr,
                currentStr
            )

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                alarm.id.toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(context.getString(R.string.alarm_triggered_title))
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            notificationManager.notify(alarm.id.toInt(), notification)
        } catch (_: Exception) {
        }
    }
}
