package com.moneycontrol.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// LENT = you gave money to someone (they owe you)
// BORROWED = someone gave money to you (you owe them)
enum class LendingDirection { LENT, BORROWED }

@Entity(tableName = "lending_records")
data class LendingRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personName: String,
    val amount: Double,
    val direction: LendingDirection,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val dueDate: Long? = null,          // when to remind about this
    val isSettled: Boolean = false,
    val settledAt: Long? = null,
    val reminderEnabled: Boolean = true
)
