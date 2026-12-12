package com.moneycontrol.app.repository

import com.moneycontrol.app.data.*
import com.moneycontrol.app.data.Target
import kotlinx.coroutines.flow.Flow

class MoneyRepository(private val db: AppDatabase) {

    // --- Transactions ---
    fun allTransactions(): Flow<List<Transaction>> = db.transactionDao().getAll()
    fun transactionsBetween(start: Long, end: Long) = db.transactionDao().getBetween(start, end)
    fun expenseByCategory(start: Long, end: Long) = db.transactionDao().getExpenseByCategory(start, end)
    fun totalExpense(start: Long, end: Long) = db.transactionDao().getTotalExpense(start, end)
    fun totalIncome(start: Long, end: Long) = db.transactionDao().getTotalIncome(start, end)

    suspend fun addTransaction(t: Transaction) = db.transactionDao().insert(t)
    suspend fun updateTransaction(t: Transaction) = db.transactionDao().update(t)
    suspend fun deleteTransaction(t: Transaction) = db.transactionDao().delete(t)
    suspend fun categorySpend(category: String, start: Long, end: Long) =
        db.transactionDao().getCategorySpend(category, start, end)

    fun categorySpendFlow(category: String, start: Long, end: Long): Flow<Double> =
        db.transactionDao().getCategorySpendFlow(category, start, end)

    suspend fun clearAllTransactions() = db.transactionDao().deleteAll()


    // --- Targets ---
    fun activeTargets(): Flow<List<Target>> = db.targetDao().getActiveTargets()
    fun allTargets(): Flow<List<Target>> = db.targetDao().getAllTargets()
    suspend fun addTarget(t: Target) = db.targetDao().insert(t)
    suspend fun updateTarget(t: Target) = db.targetDao().update(t)
    suspend fun deleteTarget(t: Target) = db.targetDao().delete(t)

    // --- Lending ---
    fun unsettledLending(): Flow<List<LendingRecord>> = db.lendingDao().getUnsettled()
    fun allLending(): Flow<List<LendingRecord>> = db.lendingDao().getAll()
    suspend fun addLending(l: LendingRecord) = db.lendingDao().insert(l)
    suspend fun updateLending(l: LendingRecord) = db.lendingDao().update(l)
    suspend fun deleteLending(l: LendingRecord) = db.lendingDao().delete(l)

    // --- Categories ---
    fun allCategories(): Flow<List<Category>> = db.categoryDao().getAll()
    suspend fun addCategory(c: Category) = db.categoryDao().insert(c)

    suspend fun seedDefaultCategoriesIfEmpty() {
        val defaults = DefaultCategories.expense.map { Category(it, isExpense = true, isDefault = true) } +
                DefaultCategories.income.map { Category(it, isExpense = false, isDefault = true) }
        db.categoryDao().insertAll(defaults)
    }
}
