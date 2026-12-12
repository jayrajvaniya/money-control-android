package com.moneycontrol.app.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name
    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)

    @TypeConverter
    fun fromTransactionSource(value: TransactionSource): String = value.name
    @TypeConverter
    fun toTransactionSource(value: String): TransactionSource = TransactionSource.valueOf(value)

    @TypeConverter
    fun fromTargetPeriod(value: TargetPeriod): String = value.name
    @TypeConverter
    fun toTargetPeriod(value: String): TargetPeriod = TargetPeriod.valueOf(value)

    @TypeConverter
    fun fromLendingDirection(value: LendingDirection): String = value.name
    @TypeConverter
    fun toLendingDirection(value: String): LendingDirection = LendingDirection.valueOf(value)
}
