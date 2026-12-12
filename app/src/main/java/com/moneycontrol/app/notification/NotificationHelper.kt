package com.moneycontrol.app.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.moneycontrol.app.data.LendingRecord
import com.moneycontrol.app.data.Transaction
import com.moneycontrol.app.data.TransactionType

object NotificationHelper {

    const val CHANNEL_TRANSACTIONS = "transactions"
    const val CHANNEL_REMINDERS = "reminders"
    const val CHANNEL_TARGETS = "targets"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)

        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_TRANSACTIONS, "Detected Transactions", NotificationManager.IMPORTANCE_DEFAULT)
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_REMINDERS, "Lending Reminders", NotificationManager.IMPORTANCE_HIGH)
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_TARGETS, "Target Alerts", NotificationManager.IMPORTANCE_HIGH)
        )
    }

    fun showTransactionDetected(context: Context, transaction: Transaction) {
        val verb = if (transaction.type == TransactionType.EXPENSE) "spent" else "received"
        val notification = NotificationCompat.Builder(context, CHANNEL_TRANSACTIONS)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle("Transaction detected")
            .setContentText("You $verb ₹${transaction.amount} — tap to categorize")
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(transaction.id.toInt(), notification)
    }

    fun showLendingReminder(context: Context, record: LendingRecord) {
        val text = if (record.direction.name == "LENT")
            "Reminder: ${record.personName} owes you ₹${record.amount}"
        else
            "Reminder: You owe ${record.personName} ₹${record.amount}"

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(android.R.drawable.stat_notify_more)
            .setContentTitle("Money reminder")
            .setContentText(text)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(record.id.toInt() + 100000, notification)
    }

    fun showTargetAlert(context: Context, targetName: String, percentUsed: Int) {
        val notification = NotificationCompat.Builder(context, CHANNEL_TARGETS)
            .setSmallIcon(android.R.drawable.stat_sys_warning)
            .setContentTitle("Target alert: $targetName")
            .setContentText("You've used $percentUsed% of this target")
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(targetName.hashCode(), notification)
    }
}
