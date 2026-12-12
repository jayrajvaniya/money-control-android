package com.moneycontrol.app.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.moneycontrol.app.MoneyControlApp
import com.moneycontrol.app.data.Transaction
import com.moneycontrol.app.data.TransactionSource
import com.moneycontrol.app.notification.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Listens for incoming SMS broadcasts. When a message looks like a bank
 * transaction alert, it's parsed and saved automatically as a Transaction
 * with source = AUTO_SMS, then the user gets a quick confirmation notification.
 *
 * Only SENDER IDs typically used by banks (short alphanumeric codes like
 * "HDFCBK", "SBIINB") tend to trigger this reliably in practice, but this
 * receiver deliberately checks message CONTENT instead of sender ID, since
 * sender IDs vary a lot by carrier/region.
 */
class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        val app = context.applicationContext as? MoneyControlApp ?: return

        for (msg in messages) {
            val sender = msg.originatingAddress ?: continue
            val body = msg.messageBody ?: continue

            if (!SmsParser.isLikelyBankSms(sender, body)) continue

            val parsed = SmsParser.parse(body) ?: continue

            val transaction = Transaction(
                amount = parsed.amount,
                type = parsed.type,
                category = "Uncategorized",
                note = parsed.merchantOrPerson ?: "",
                paymentMode = parsed.paymentMode,
                source = TransactionSource.AUTO_SMS,
                rawSmsBody = body
            )

            CoroutineScope(Dispatchers.IO).launch {
                app.repository.addTransaction(transaction)
                NotificationHelper.showTransactionDetected(context, transaction)
            }
        }
    }
}
