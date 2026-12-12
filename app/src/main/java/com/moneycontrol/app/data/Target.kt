package com.moneycontrol.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TargetPeriod { DAILY, WEEKLY, MONTHLY, CUSTOM }

@Entity(tableName = "targets")
data class Target(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    // "All" means overall spend target; otherwise a specific category name
    val category: String = "All",
    val limitAmount: Double,
    val period: TargetPeriod,
    // Only used when period == CUSTOM
    val customStartMillis: Long? = null,
    val customEndMillis: Long? = null,
    val isActive: Boolean = true
)
