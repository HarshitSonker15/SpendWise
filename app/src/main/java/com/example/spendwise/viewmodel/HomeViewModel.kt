package com.example.spendwise.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendwise.data.local.SpendWiseDatabase
import com.example.spendwise.data.model.Transaction
import com.example.spendwise.data.repository.SpendWiseRepository
import com.example.spendwise.utils.DateUtils
import com.example.spendwise.utils.SpendAnalyzer
import com.example.spendwise.utils.SpendInsight
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CategorySpending(
    val category: String,
    val amount: Double,
    val percentage: Float
)

data class DailySpending(
    val dayLabel: String,
    val amount: Double
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SpendWiseRepository

    val totalIncome: StateFlow<Double>
    val totalExpenses: StateFlow<Double>
    val balance: StateFlow<Double>
    val recentTransactions: StateFlow<List<Transaction>>
    val spendInsights: StateFlow<List<SpendInsight>>
    val categoryBreakdown: StateFlow<List<CategorySpending>>
    val weeklySpending: StateFlow<List<DailySpending>>

    init {
        val db = SpendWiseDatabase.getDatabase(application)
        repository = SpendWiseRepository(db.transactionDao(), db.savingsGoalDao())

        totalIncome = repository.totalIncome
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        totalExpenses = repository.totalExpenses
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        balance = combine(repository.totalIncome, repository.totalExpenses) { income, expenses ->
            income - expenses
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        recentTransactions = repository.allTransactions
            .map { it.take(5) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Smart spend insights
        val todayStart = DateUtils.getStartOfDay()
        val todayEnd = DateUtils.getEndOfDay()
        val weekStart = DateUtils.getStartOfWeek()
        val weekEnd = DateUtils.getEndOfWeek()
        val lastWeekStart = DateUtils.getStartOfLastWeek()
        val lastWeekEnd = DateUtils.getEndOfLastWeek()

        spendInsights = combine(
            repository.getExpensesBetween(todayStart, todayEnd),
            repository.allTransactions,
            repository.getExpensesBetween(weekStart, weekEnd),
            repository.getExpensesBetween(lastWeekStart, lastWeekEnd)
        ) { todayExpense, allTx, weekExpense, lastWeekExpense ->
            SpendAnalyzer.analyzeSpending(todayExpense, allTx, weekExpense, lastWeekExpense)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Category breakdown for this month
        val monthStart = DateUtils.getStartOfMonth()
        val monthEnd = DateUtils.getEndOfMonth()
        categoryBreakdown = repository.getExpenseTransactionsBetween(monthStart, monthEnd)
            .map { transactions ->
                val grouped = transactions.groupBy { it.category }
                val total = transactions.sumOf { it.amount }
                grouped.map { (category, txList) ->
                    val amount = txList.sumOf { it.amount }
                    CategorySpending(
                        category = category,
                        amount = amount,
                        percentage = if (total > 0) (amount / total * 100).toFloat() else 0f
                    )
                }.sortedByDescending { it.amount }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Weekly spending trend (per day)
        weeklySpending = repository.getExpenseTransactionsBetween(weekStart, weekEnd)
            .map { transactions ->
                val days = DateUtils.getDaysOfCurrentWeek()
                days.map { (dayStart, dayEnd) ->
                    val dayTx = transactions.filter { it.date in dayStart..dayEnd }
                    DailySpending(
                        dayLabel = DateUtils.formatDay(dayStart),
                        amount = dayTx.sumOf { it.amount }
                    )
                }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }
}
