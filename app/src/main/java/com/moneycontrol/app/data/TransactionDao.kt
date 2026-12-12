package com.moneycontrol.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

data class CategoryTotal(val category: String, val total: Double)
data class DayTotal(val dayBucket: String, val income: Double, val expense: Double)

@Dao
interface TransactionDao {

    @Insert
    suspend fun insert(transaction: Transaction): Long

    @Update
    suspend fun update(transaction: Transaction)

    @Delete
    suspend fun delete(transaction: Transaction)

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAll(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    fun getBetween(start: Long, end: Long): Flow<List<Transaction>>

    @Query("""
        SELECT category as category, SUM(amount) as total FROM transactions
        WHERE type = 'EXPENSE' AND timestamp BETWEEN :start AND :end
        GROUP BY category ORDER BY total DESC
    """)
    fun getExpenseByCategory(start: Long, end: Long): Flow<List<CategoryTotal>>

    @Query("SELECT COALESCE(SUM(amount),0) FROM transactions WHERE type = 'EXPENSE' AND timestamp BETWEEN :start AND :end")
    fun getTotalExpense(start: Long, end: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount),0) FROM transactions WHERE type = 'INCOME' AND timestamp BETWEEN :start AND :end")
    fun getTotalIncome(start: Long, end: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount),0) FROM transactions WHERE type = 'EXPENSE' AND category = :category AND timestamp BETWEEN :start AND :end")
    suspend fun getCategorySpend(category: String, start: Long, end: Long): Double

    @Query("SELECT COALESCE(SUM(amount),0) FROM transactions WHERE type = 'EXPENSE' AND category = :category AND timestamp BETWEEN :start AND :end")
    fun getCategorySpendFlow(category: String, start: Long, end: Long): Flow<Double>

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()
}
