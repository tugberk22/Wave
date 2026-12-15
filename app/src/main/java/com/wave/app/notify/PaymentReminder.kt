package com.wave.app.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.wave.app.MainActivity
import com.wave.app.R
import com.wave.app.WaveApp
import com.wave.app.data.RecurringItem
import com.wave.app.util.formatMoney
import java.time.LocalDate
import java.time.YearMonth
import java.util.concurrent.TimeUnit

object PaymentReminder {
    private const val CHANNEL_ID = "payment_reminders"
    private const val WORK_NAME = "daily_payment_check"

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Ödeme hatırlatıcıları",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Kira ve abonelik ödemelerinden bir gün önce hatırlatır" }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun scheduleDailyCheck(context: Context) {
        val request = PeriodicWorkRequestBuilder<DailyCheckWorker>(1, TimeUnit.DAYS).build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    fun itemsDueTomorrow(items: List<RecurringItem>, today: LocalDate = LocalDate.now()): List<RecurringItem> {
        val tomorrow = today.plusDays(1)
        val monthOfTomorrow = YearMonth.from(tomorrow)
        return items.filter { item ->
            !item.isIncome && item.dayOfMonth.coerceIn(1, monthOfTomorrow.lengthOfMonth()) == tomorrow.dayOfMonth
        }
    }

    fun canNotify(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    fun showReminder(context: Context, item: RecurringItem) {
        if (!canNotify(context)) return
        val openAppIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Yarın ödeme günü")
            .setContentText("${item.title}: ${formatMoney(item.amount)}")
            .setContentIntent(openAppIntent)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(item.id.toInt(), notification)
        } catch (_: SecurityException) {
        }
    }
}

class DailyCheckWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as WaveApp
        app.repository.applyRecurringItems()
        if (app.settings.state.value.reminderEnabled) {
            PaymentReminder.itemsDueTomorrow(app.repository.allRecurringItems())
                .forEach { PaymentReminder.showReminder(applicationContext, it) }
        }
        return Result.success()
    }
}
