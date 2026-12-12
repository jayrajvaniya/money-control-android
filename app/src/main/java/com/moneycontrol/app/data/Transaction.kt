package com.moneycontrol.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType { INCOME, EXPENSE }

enum class TransactionSource { MANUAL, AUTO_SMS, AUTO_NOTIFICATION }

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val type: TransactionType,
    val category: String,
    val note: String = "",
    val paymentMode: String = "Bank",   // Cash, Bank, UPI, Card...
    val timestamp: Long = System.currentTimeMillis(),
    val source: TransactionSource = TransactionSource.MANUAL,
    // Raw SMS text kept only when source == AUTO_SMS, useful for debugging/re-parsing
    val rawSmsBody: String? = null
)
