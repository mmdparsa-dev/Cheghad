package com.mmdparsadev.cheghad.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.mmdparsadev.cheghad.MainActivity
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.database.AppDatabase
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.PriceDirection
import com.mmdparsadev.cheghad.data.repository.SettingsRepository
import com.mmdparsadev.cheghad.data.repository.UserSettings
import com.mmdparsadev.cheghad.utils.formatCompactNotificationPrice
import com.mmdparsadev.cheghad.utils.formatPercent
import com.mmdparsadev.cheghad.utils.formatPriceWithUnit
import com.mmdparsadev.cheghad.utils.getLocalizedTitle
import com.mmdparsadev.cheghad.utils.toLocalizedDigits
import com.mmdparsadev.cheghad.worker.LiveCurrencyNotificationWorker
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object LivePriceNotificationManager {
    const val CHANNEL_ID = "live_price_updates_channel"
    const val NOTIFICATION_ID = 9601
    const val UNIQUE_PERIODIC_WORK_NAME = "LiveCurrencyNotificationSync"
    const val UNIQUE_IMMEDIATE_WORK_NAME = "LiveCurrencyNotificationImmediate"
    const val MIN_INTERVAL_MINUTES = 15

    fun hasPostNotificationsPermission(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
    }

    fun canPostPromotedNotifications(context: Context): Boolean {
        return try {
            NotificationManagerCompat.from(context).canPostPromotedNotifications()
        } catch (_: Exception) {
            false
        }
    }

    fun createPromotionSettingsIntent(context: Context): Intent {
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA -> {
                Intent(Settings.ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }

            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }

            else -> {
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
        }
    }

    fun findTargetCurrency(items: List<CurrencyItem>, preferredKey: String): CurrencyItem? {
        if (items.isEmpty()) return null
        return items.firstOrNull { (val id, val symbol) ->
            symbol.equals(preferredKey, ignoreCase = true) ||
                    id.equals(preferredKey, ignoreCase = true)
        } ?: items.firstOrNull { it.symbol.equals("USD", ignoreCase = true) }
        ?: items.firstOrNull()
    }

    fun ensureNotificationChannel(context: Context, manager: NotificationManager) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.live_notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.live_notification_channel_description)
            setSound(null, null)
            enableVibration(false)
            enableLights(false)
            setShowBadge(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
    }

    internal fun buildLivePriceNotification(
        context: Context,
        item: CurrencyItem,
        settings: UserSettings,
        nowMillis: Long = System.currentTimeMillis()
    ): Notification {
        val compactChip = formatCompactNotificationPrice(item.currentPrice, settings.digitType)
        val localizedTitle = getLocalizedTitle(item.symbol, item.title)
        val fullPrice =
            formatPriceWithUnit(context, item.currentPrice, item.symbol, settings.digitType)
        val changeText = formatPercent(item.changePercentage, settings.digitType)
        val trendPrefix = when (item.priceDirection) {
            PriceDirection.Up -> "▲ "
            PriceDirection.Down -> "▼ "
            PriceDirection.Unchanged -> ""
        }
        val formattedTime = SimpleDateFormat("HH:mm", Locale.US)
            .format(Date(nowMillis))
            .toLocalizedDigits(settings.digitType)
        val updatedLabel = context.getString(R.string.live_notification_updated_at, formattedTime)

        val contentTitle = "$localizedTitle • $fullPrice"
        val contentText = "$trendPrefix$changeText • $updatedLabel"
        val bigText = "$fullPrice\n$trendPrefix$changeText • $updatedLabel"

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val visibility = if (settings.liveNotificationShowOnLockscreen) {
            NotificationCompat.VISIBILITY_PUBLIC
        } else {
            NotificationCompat.VISIBILITY_SECRET
        }

        // Android 16 promotes ongoing notifications configured with a short chip text and eligible standard/BigText style.
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_live)
            .setContentTitle(contentTitle)
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setShortCriticalText(compactChip)
            .setOngoing(true)
            .setRequestPromotedOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setShowWhen(true)
            .setWhen(nowMillis)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setVisibility(visibility)
            .setContentIntent(pendingIntent)
            .build()
    }

    fun showOrUpdate(
        context: Context,
        items: List<CurrencyItem>,
        settings: UserSettings,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (!settings.liveNotificationEnabled) {
            cancel(context)
            return false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        val targetItem = findTargetCurrency(items, settings.liveNotificationCurrencySymbol)
            ?: return false

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureNotificationChannel(context, notificationManager)
        val notification = buildLivePriceNotification(context, targetItem, settings, nowMillis)
        notificationManager.notify(NOTIFICATION_ID, notification)
        return true
    }

    fun cancel(context: Context) {
        try {
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(NOTIFICATION_ID)
        } catch (_: Exception) {
        }
    }

    suspend fun refreshFromCacheOrScheduleFetch(context: Context) {
        val settings = SettingsRepository(context).settingsFlow.first()
        if (!settings.liveNotificationEnabled) {
            cancel(context)
            return
        }
        val cached = try {
            AppDatabase.getDatabase(context).currencyDao().getAllCurrencies()
        } catch (_: Exception) {
            currentCoroutineContext().ensureActive()
            emptyList()
        }
        if (cached.isNotEmpty()) {
            showOrUpdate(context, cached, settings)
        } else {
            enqueueImmediateSync(context)
        }
    }

    suspend fun refreshIfEnabled(context: Context, items: List<CurrencyItem>) {
        if (items.isEmpty()) return
        val settings = SettingsRepository(context).settingsFlow.first()
        if (settings.liveNotificationEnabled) {
            showOrUpdate(context, items, settings)
        }
    }

    fun syncSchedule(
        context: Context,
        settings: UserSettings,
        replaceExisting: Boolean = false
    ) {
        try {
            val workManager = WorkManager.getInstance(context.applicationContext)
            if (!settings.liveNotificationEnabled) {
                workManager.cancelUniqueWork(UNIQUE_PERIODIC_WORK_NAME)
                workManager.cancelUniqueWork(UNIQUE_IMMEDIATE_WORK_NAME)
                return
            }

            val intervalMinutes =
                settings.liveNotificationIntervalMinutes.coerceAtLeast(MIN_INTERVAL_MINUTES)
                    .toLong()
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<LiveCurrencyNotificationWorker>(
                intervalMinutes,
                TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .build()

            val policy = if (replaceExisting) {
                ExistingPeriodicWorkPolicy.UPDATE
            } else {
                ExistingPeriodicWorkPolicy.KEEP
            }
            workManager.enqueueUniquePeriodicWork(UNIQUE_PERIODIC_WORK_NAME, policy, request)
        } catch (_: Exception) {
        }
    }

    private fun enqueueImmediateSync(context: Context) {
        try {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = OneTimeWorkRequestBuilder<LiveCurrencyNotificationWorker>()
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                UNIQUE_IMMEDIATE_WORK_NAME,
                ExistingWorkPolicy.KEEP,
                request
            )
        } catch (_: Exception) {
        }
    }
}
