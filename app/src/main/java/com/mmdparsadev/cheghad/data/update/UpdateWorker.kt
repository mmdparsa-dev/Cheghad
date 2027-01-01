package com.mmdparsadev.cheghad.data.update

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
import androidx.core.content.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.mmdparsadev.cheghad.BuildConfig
import com.mmdparsadev.cheghad.data.api.NetworkProxyManager
import com.mmdparsadev.cheghad.MainActivity
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.repository.dataStore
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

class UpdateWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        if (!BuildConfig.ENABLE_SELF_UPDATE) return Result.success()
        NetworkProxyManager.ensureInitialized(appContext)
        return try {
            val downloadBeta = appContext.dataStore.data.map {
                it[booleanPreferencesKey("download_beta_versions")] ?: false
            }.first()

            val result = UpdateManager.checkForUpdate(BuildConfig.VERSION_NAME, downloadBeta)
            val release = result.getOrNull()

            if (release != null) {
                UpdateManager.setPendingUpdate(release)

                val prefs =
                    appContext.getSharedPreferences("cheghad_update_prefs", Context.MODE_PRIVATE)
                val lastNotifiedTag = prefs.getString("last_notified_tag", "")

                if (!MainActivity.isAppInForeground && lastNotifiedTag != release.tagName) {
                    sendUpdateNotification(appContext, release)
                    prefs.edit { putString("last_notified_tag", release.tagName) }
                }
            }
            Result.success()
        } catch (_: Exception) {
            currentCoroutineContext().ensureActive()
            Result.retry()
        }
    }

    companion object {
        const val CHANNEL_ID = "app_updates_channel"
        const val NOTIFICATION_ID = 2026

        fun schedulePeriodicCheck(context: Context) {
            if (!BuildConfig.ENABLE_SELF_UPDATE) return
            try {
                val constraints = Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()

                val updateWorkRequest = PeriodicWorkRequestBuilder<UpdateWorker>(6, TimeUnit.HOURS)
                    .setConstraints(constraints)
                    .build()

                WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                    "CheghadPeriodicUpdateCheck",
                    ExistingPeriodicWorkPolicy.KEEP,
                    updateWorkRequest
                )
            } catch (_: Exception) {
            }
        }

        fun sendUpdateNotification(context: Context, release: GitHubRelease) {
            if (!BuildConfig.ENABLE_SELF_UPDATE) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }

            try {
                val notificationManager =
                    context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        context.getString(R.string.settings_update_check_title),
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = context.getString(R.string.update_dialog_title)
                    }
                    notificationManager.createNotificationChannel(channel)
                }

                val intent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("SHOW_UPDATE_DIALOG", true)
                    putExtra("RELEASE_DATA", UpdateManager.encodeRelease(release))
                }

                val pendingIntent = PendingIntent.getActivity(
                    context,
                    0,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val body = release.body ?: context.getString(R.string.update_no_changelog)
                val fullText =
                    context.getString(R.string.update_ready_to_install, release.tagName, body)

                val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.stat_sys_download_done)
                    .setContentTitle(
                        context.getString(
                            R.string.update_new_version_available,
                            release.tagName
                        )
                    )
                    .setContentText(fullText)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(fullText))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent)
                    .build()

                notificationManager.notify(NOTIFICATION_ID, notification)
            } catch (_: Exception) {
            }
        }
    }
}
