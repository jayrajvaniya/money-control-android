package com.moneycontrol.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.moneycontrol.app.data.*
import com.moneycontrol.app.data.Target
import com.moneycontrol.app.repository.MoneyRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class MainViewModel(private val application: android.app.Application, private val repository: MoneyRepository) : ViewModel() {

    // --- Time range helpers (week/month) ---
    fun startOfToday(): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun startOfWeek(): Long = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun startOfMonth(): Long = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun now(): Long = System.currentTimeMillis()

    // --- Transactions ---
    val allTransactions = repository.allTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val prefs = application.getSharedPreferences("money_control_prefs", android.content.Context.MODE_PRIVATE)

    private val _initialCash = MutableStateFlow(prefs.getFloat("initial_cash", 0f).toDouble())
    val initialCash = _initialCash.asStateFlow()

    private val _initialUpi = MutableStateFlow(prefs.getFloat("initial_upi", 0f).toDouble())
    val initialUpi = _initialUpi.asStateFlow()

    fun updateInitialBalances(cash: Double, upi: Double) {
        prefs.edit().putFloat("initial_cash", cash.toFloat()).putFloat("initial_upi", upi.toFloat()).apply()
        _initialCash.value = cash
        _initialUpi.value = upi
    }

    val cashBalance = combine(allTransactions, initialCash) { txs, initCash ->
        val income = txs.filter { it.type == TransactionType.INCOME && it.paymentMode == "Cash" }.sumOf { it.amount }
        val expense = txs.filter { it.type == TransactionType.EXPENSE && it.paymentMode == "Cash" }.sumOf { it.amount }
        initCash + income - expense
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val upiBalance = combine(allTransactions, initialUpi) { txs, initUpi ->
        val income = txs.filter { it.type == TransactionType.INCOME && it.paymentMode != "Cash" }.sumOf { it.amount }
        val expense = txs.filter { it.type == TransactionType.EXPENSE && it.paymentMode != "Cash" }.sumOf { it.amount }
        initUpi + income - expense
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalBalance = combine(cashBalance, upiBalance) { cash, upi ->
        cash + upi
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)


    fun monthlyExpenseByCategory(): Flow<List<CategoryTotal>> =
        repository.expenseByCategory(startOfMonth(), now())

    fun monthlyTotalExpense(): Flow<Double> = repository.totalExpense(startOfMonth(), now())
    fun monthlyTotalIncome(): Flow<Double> = repository.totalIncome(startOfMonth(), now())
    fun weeklyTotalExpense(): Flow<Double> = repository.totalExpense(startOfWeek(), now())

    fun addTransaction(
        amount: Double, type: TransactionType, category: String,
        note: String, paymentMode: String
    ) {
        viewModelScope.launch {
            repository.addTransaction(
                Transaction(amount = amount, type = type, category = category, note = note, paymentMode = paymentMode)
            )
        }
    }

    fun deleteTransaction(t: Transaction) {
        viewModelScope.launch { repository.deleteTransaction(t) }
    }

    fun updateTransactionCategory(t: Transaction, newCategory: String) {
        viewModelScope.launch { repository.updateTransaction(t.copy(category = newCategory)) }
    }

    // --- Categories ---
    val categories = repository.allCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Targets ---
    val activeTargets = repository.activeTargets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addTarget(name: String, category: String, limit: Double, period: TargetPeriod) {
        viewModelScope.launch {
            repository.addTarget(Target(name = name, category = category, limitAmount = limit, period = period))
        }
    }

    fun deleteTarget(t: Target) {
        viewModelScope.launch { repository.deleteTarget(t) }
    }

    fun spendForTarget(target: Target): Flow<Double> {
        val start = when (target.period) {
            TargetPeriod.DAILY -> startOfToday()
            TargetPeriod.WEEKLY -> startOfWeek()
            TargetPeriod.MONTHLY -> startOfMonth()
            TargetPeriod.CUSTOM -> target.customStartMillis ?: startOfMonth()
        }
        val end = if (target.period == TargetPeriod.CUSTOM) target.customEndMillis ?: now() else now()
        return if (target.category == "All") {
            repository.totalExpense(start, end)
        } else {
            repository.categorySpendFlow(target.category, start, end)
        }
    }

    fun clearAllTransactions() {
        viewModelScope.launch {
            repository.clearAllTransactions()
        }
    }

    // --- Lending ---
    val unsettledLending = repository.unsettledLending()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLending = repository.allLending()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addLending(personName: String, amount: Double, direction: LendingDirection, note: String, dueDate: Long?) {
        viewModelScope.launch {
            repository.addLending(
                LendingRecord(personName = personName, amount = amount, direction = direction, note = note, dueDate = dueDate)
            )
        }
    }

    fun markSettled(record: LendingRecord) {
        viewModelScope.launch {
            repository.updateLending(record.copy(isSettled = true, settledAt = System.currentTimeMillis()))
        }
    }

    fun deleteLending(record: LendingRecord) {
        viewModelScope.launch { repository.deleteLending(record) }
    }
}

class MainViewModelFactory(private val application: android.app.Application, private val repository: MoneyRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return MainViewModel(application, repository) as T
    }
}
