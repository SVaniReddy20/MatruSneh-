package com.matrusneh.app.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.matrusneh.app.R

class CheckupReminderWorker(
    private val context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    companion object {
        const val CHANNEL_ID = "checkup_reminders"
        const val KEY_CHECKUP_NAME = "checkup_name"
        const val KEY_DAYS_REMAINING = "days_remaining"
        const val NOTIFICATION_ID = 1001
    }

    override fun doWork(): Result {
        val checkupName = inputData.getString(KEY_CHECKUP_NAME) ?: "Check-up"
        val daysRemaining = inputData.getInt(KEY_DAYS_REMAINING, 0)

        createNotificationChannel()
        showNotification(checkupName, daysRemaining)

        return Result.success()
    }

    private fun createNotificationChannel() {
        // Required for Android 8.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Check-up Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for upcoming scans and vaccinations"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun showNotification(checkupName: String, daysRemaining: Int) {
        val message = when {
            daysRemaining == 0 -> "Your $checkupName is TODAY! Please visit the hospital."
            daysRemaining == 1 -> "Your $checkupName is TOMORROW. Be prepared!"
            else -> "Your $checkupName is in $daysRemaining days. Don't forget!"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Check-up Reminder • ಪರೀಕ್ಷೆ ಜ್ಞಾಪನ")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            // Handle case where notification permission not granted (Android 13+)
            e.printStackTrace()
        }
    }
}
