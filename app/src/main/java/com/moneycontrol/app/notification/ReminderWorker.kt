package com.moneycontrol.app.notification

import android.content.Context
import androidx.work.*
import com.moneycontrol.app.MoneyControlApp
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Runs once a day. Checks for lending records whose due date has arrived
 * (or passed) and are still unsettled, and fires a reminder for each.
 */
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as MoneyControlApp
        val now = System.currentTimeMillis()

        // Take a single snapshot of unsettled records and notify for anything
        // due today or earlier.
        val unsettled = app.repository.unsettledLending().first()
        unsettled
            .filter { it.reminderEnabled && it.dueDate != null && it.dueDate!! <= now }
            .forEach { record ->
                NotificationHelper.showLendingReminder(applicationContext, record)
            }

        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "daily_reminder_check"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(1, TimeUnit.HOURS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
