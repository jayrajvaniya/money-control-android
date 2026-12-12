package com.moneycontrol.app.sms

import com.moneycontrol.app.data.TransactionType
import java.util.regex.Pattern

data class ParsedTransaction(
    val amount: Double,
    val type: TransactionType,
    val merchantOrPerson: String?,
    val paymentMode: String
)

/**
 * Parses bank SMS text into a transaction. Tuned for common Indian bank alert
 * formats (HDFC, SBI, ICICI, Axis, Kotak etc). Not exhaustive — banks change
 * wording often, so this uses flexible keyword-based matching rather than
 * exact per-bank templates. Extend the keyword lists below as you find SMS
 * that don't get picked up correctly.
 */
object SmsParser {

    // Strong indicators that money left the user's account
    private val strongDebitPattern = Pattern.compile(
        "\\b(?:debited|spent|paid|withdrawn|sent|transfer to|transferred to|dr\\.?\\s+from\\s+(?:a/c|acc|account))\\b",
        Pattern.CASE_INSENSITIVE
    )

    // Strong indicators that money entered the user's account
    private val strongCreditPattern = Pattern.compile(
        "\\b(?:credited|received|deposit|transfer from|transferred from|cr\\.?\\s+to\\s+(?:a/c|acc|account))\\b",
        Pattern.CASE_INSENSITIVE
    )

    // Weak/generic indicators
    private val weakDebitPattern = Pattern.compile(
        "\\b(?:debit|dr\\.?)\\b",
        Pattern.CASE_INSENSITIVE
    )

    private val weakCreditPattern = Pattern.compile(
        "\\b(?:credit|cr\\.?)\\b",
        Pattern.CASE_INSENSITIVE
    )

    // Filters out SMS that mention a transaction but aren't real alerts
    // (OTPs, promotional messages, balance-only queries)
    private val ignoreKeywords = listOf(
        "otp", "one time password", "will be credited", "offer", "cashback offer",
        "apply now", "loan offer", "avail now"
    )

    private val amountPattern = Pattern.compile(
        "(?:rs\\.?|inr|₹)\\s?([0-9,]+(?:\\.[0-9]{1,2})?)",
        Pattern.CASE_INSENSITIVE
    )

    fun isLikelyBankSms(sender: String, body: String): Boolean {
        val lower = body.lowercase()
        if (ignoreKeywords.any { lower.contains(it) }) return false
        val hasAmount = amountPattern.matcher(lower).find()
        val hasAction = strongDebitPattern.matcher(lower).find() ||
                        strongCreditPattern.matcher(lower).find() ||
                        weakDebitPattern.matcher(lower).find() ||
                        weakCreditPattern.matcher(lower).find()
        return hasAmount && hasAction
    }

    fun parse(body: String): ParsedTransaction? {
        val lower = body.lowercase()
        if (ignoreKeywords.any { lower.contains(it) }) return null

        val matcher = amountPattern.matcher(lower)
        if (!matcher.find()) return null
        val amountStr = matcher.group(1)?.replace(",", "") ?: return null
        val amount = amountStr.toDoubleOrNull() ?: return null

        val hasStrongDebit = strongDebitPattern.matcher(lower).find()
        val hasStrongCredit = strongCreditPattern.matcher(lower).find()
        val hasWeakDebit = weakDebitPattern.matcher(lower).find()
        val hasWeakCredit = weakCreditPattern.matcher(lower).find()

        val type = when {
            hasStrongDebit && !hasStrongCredit -> TransactionType.EXPENSE
            hasStrongCredit && !hasStrongDebit -> TransactionType.INCOME
            hasStrongDebit && hasStrongCredit -> {
                val debitMatcher = strongDebitPattern.matcher(lower)
                val creditMatcher = strongCreditPattern.matcher(lower)
                val debitStart = if (debitMatcher.find()) debitMatcher.start() else Int.MAX_VALUE
                val creditStart = if (creditMatcher.find()) creditMatcher.start() else Int.MAX_VALUE
                if (debitStart < creditStart) TransactionType.EXPENSE else TransactionType.INCOME
            }
            hasWeakDebit && !hasWeakCredit -> TransactionType.EXPENSE
            hasWeakCredit && !hasWeakDebit -> TransactionType.INCOME
            hasWeakDebit && hasWeakCredit -> {
                val debitMatcher = weakDebitPattern.matcher(lower)
                val creditMatcher = weakCreditPattern.matcher(lower)
                val debitStart = if (debitMatcher.find()) debitMatcher.start() else Int.MAX_VALUE
                val creditStart = if (creditMatcher.find()) creditMatcher.start() else Int.MAX_VALUE
                if (debitStart < creditStart) TransactionType.EXPENSE else TransactionType.INCOME
            }
            else -> return null
        }

        val paymentMode = when {
            lower.contains("upi") || lower.contains("@") -> "UPI"
            lower.contains("neft") || lower.contains("imps") || lower.contains("rtgs") -> "Bank Transfer"
            lower.contains("card") -> "Card"
            lower.contains("atm") -> "Cash (ATM)"
            else -> "Bank"
        }

        val merchant = extractMerchantOrPerson(body)

        return ParsedTransaction(amount, type, merchant, paymentMode)
    }

    private fun extractMerchantOrPerson(body: String): String? {
        // Tries a few common patterns: "VPA/UPI ID", "to XYZ", "at XYZ", "from XYZ", "VPA name@bank"
        val patterns = listOf(
            Pattern.compile("([\\w.\\-]+@[a-zA-Z0-9.-]+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?:to|At)\\s+([A-Za-z0-9 &._-]{2,30})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("from\\s+([A-Za-z0-9 &._-]{2,30})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("VPA\\s+([\\w.\\-]+@[\\w]+)", Pattern.CASE_INSENSITIVE)
        )
        for (p in patterns) {
            val m = p.matcher(body)
            if (m.find()) {
                return m.group(1)?.trim()?.split(Regex("\\s{2,}|\\.|,"))?.first()?.take(30)
            }
        }
        return null
    }
}
