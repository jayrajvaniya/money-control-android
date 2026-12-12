package com.moneycontrol.app.notification

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.moneycontrol.app.MoneyControlApp
import com.moneycontrol.app.data.Transaction
import com.moneycontrol.app.data.TransactionSource
import com.moneycontrol.app.sms.SmsParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Reads notifications posted by UPI apps (Google Pay, PhonePe, Paytm, etc.)
 * and auto-logs a transaction when the notification text looks like a
 * payment alert. This requires the user to manually grant "Notification
 * access" in system settings — it cannot be requested via a normal runtime
 * permission dialog.
 *
 * Reuses SmsParser's text-matching logic since UPI notification text
 * ("Paid ₹250 to John Doe", "You received ₹500 from Jane") follows very
 * similar patterns to bank SMS alerts.
 */
class UpiNotificationListener : NotificationListenerService() {

    // Package names of common UPI apps. Add more here if you use a different app.
    private val watchedPackages = setOf(
        "com.google.android.apps.nbu.paisa.user", // Google Pay
        "com.phonepe.app",                         // PhonePe
        "net.one97.paytm",                         // Paytm
        "in.org.npci.upiapp",                      // BHIM
        "com.amazon.mShop.android.shopping"        // Amazon Pay (notifications sometimes include UPI alerts)
    )

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName !in watchedPackages) return

        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString() ?: ""
        val text = extras.getCharSequence("android.text")?.toString() ?: ""
        val fullText = "$title $text"

        if (!SmsParser.isLikelyBankSms(sbn.packageName, fullText)) return
        val parsed = SmsParser.parse(fullText) ?: return

        val app = applicationContext as? MoneyControlApp ?: return
        val transaction = Transaction(
            amount = parsed.amount,
            type = parsed.type,
            category = "Uncategorized",
            note = parsed.merchantOrPerson ?: "",
            paymentMode = "UPI",
            source = TransactionSource.AUTO_NOTIFICATION,
            rawSmsBody = fullText
        )

        CoroutineScope(Dispatchers.IO).launch {
            app.repository.addTransaction(transaction)
            NotificationHelper.showTransactionDetected(applicationContext, transaction)
        }
    }
}
