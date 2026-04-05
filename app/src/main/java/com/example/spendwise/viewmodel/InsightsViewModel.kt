package com.example.spendwise.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendwise.data.local.SpendWiseDatabase
import com.example.spendwise.data.repository.SpendWiseRepository
import com.example.spendwise.utils.DateUtils
import kotlinx.coroutines.flow.*

data class WeeklyComparison(
    val thisWeekTotal: Double,
    val lastWeekTotal: Double,
    val percentChange: Int
)

class InsightsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SpendWiseRepository

    val categoryBreakdown: StateFlow<List<CategorySpending>>
    val weeklyComparison: StateFlow<WeeklyComparison>
    val monthlyTrend: StateFlow<List<Pair<String, Double>>>
    val topCategory: StateFlow<String>
    val totalMonthlyExpenses: StateFlow<Double>

    init {
        val db = SpendWiseDatabase.getDatabase(application)
        repository = SpendWiseRepository(db.transactionDao(), db.savingsGoalDao())

        val monthStart = DateUtils.getStartOfMonth()
        val monthEnd = DateUtils.getEndOfMonth()

        // Category breakdown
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

        // Top category
        topCategory = categoryBreakdown.map { list ->
            list.firstOrNull()?.category ?: "No data"
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "No data")

        // Monthly total expenses
        totalMonthlyExpenses = repository.getExpensesBetween(monthStart, monthEnd)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        // Weekly comparison
        val weekStart = DateUtils.getStartOfWeek()
        val weekEnd = DateUtils.getEndOfWeek()
        val lastWeekStart = DateUtils.getStartOfLastWeek()
        val lastWeekEnd = DateUtils.getEndOfLastWeek()

        weeklyComparison = combine(
            repository.getExpensesBetween(weekStart, weekEnd),
            repository.getExpensesBetween(lastWeekStart, lastWeekEnd)
        ) { thisWeek, lastWeek ->
            val percentChange = if (lastWeek > 0) {
                ((thisWeek - lastWeek) / lastWeek * 100).toInt()
            } else 0
            WeeklyComparison(thisWeek, lastWeek, percentChange)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            WeeklyComparison(0.0, 0.0, 0)
        )

        // Monthly trend (daily totals for current month)
        monthlyTrend = repository.getExpenseTransactionsBetween(monthStart, monthEnd)
            .map { transactions ->
                transactions
                    .groupBy { DateUtils.formatShortDate(it.date) }
                    .map { (date, txList) -> date to txList.sumOf { it.amount } }
                    .sortedBy { it.first }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }
}
