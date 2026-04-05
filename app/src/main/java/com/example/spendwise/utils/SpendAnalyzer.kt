package com.example.spendwise.utils

import com.example.spendwise.data.model.Transaction

data class SpendInsight(
    val message: String,
    val emoji: String,
    val severity: InsightSeverity
)

enum class InsightSeverity {
    POSITIVE, NEUTRAL, WARNING
}

object SpendAnalyzer {

    fun analyzeSpending(
        todayExpenses: Double,
        allTransactions: List<Transaction>,
        weekExpenses: Double,
        lastWeekExpenses: Double
    ): List<SpendInsight> {
        val insights = mutableListOf<SpendInsight>()

        // Calculate daily average from expense transactions
        val expenseTransactions = allTransactions.filter { it.type == "Expense" }
        if (expenseTransactions.isNotEmpty()) {
            val dates = expenseTransactions.map { DateUtils.getStartOfDay(it.date) }.distinct()
            val dailyAverage = if (dates.isNotEmpty()) {
                expenseTransactions.sumOf { it.amount } / dates.size
            } else 0.0

            if (dailyAverage > 0 && todayExpenses > 0) {
                val percentDiff = ((todayExpenses - dailyAverage) / dailyAverage * 100).toInt()
                when {
                    percentDiff > 50 -> insights.add(
                        SpendInsight(
                            "You spent ${percentDiff}% more than your daily average today",
                            "⚠️",
                            InsightSeverity.WARNING
                        )
                    )
                    percentDiff > 20 -> insights.add(
                        SpendInsight(
                            "You're spending ${percentDiff}% above your daily average",
                            "📊",
                            InsightSeverity.NEUTRAL
                        )
                    )
                    percentDiff < -20 -> insights.add(
                        SpendInsight(
                            "Great! You're spending less than usual today",
                            "🎉",
                            InsightSeverity.POSITIVE
                        )
                    )
                    else -> insights.add(
                        SpendInsight(
                            "Your spending is on track with your daily average",
                            "✅",
                            InsightSeverity.POSITIVE
                        )
                    )
                }
            }
        }

        // Weekly comparison
        if (lastWeekExpenses > 0 && weekExpenses > 0) {
            val weekDiff = ((weekExpenses - lastWeekExpenses) / lastWeekExpenses * 100).toInt()
            when {
                weekDiff > 30 -> insights.add(
                    SpendInsight(
                        "This week's spending is ${weekDiff}% higher than last week",
                        "📈",
                        InsightSeverity.WARNING
                    )
                )
                weekDiff < -10 -> insights.add(
                    SpendInsight(
                        "You've reduced spending by ${-weekDiff}% compared to last week",
                        "💪",
                        InsightSeverity.POSITIVE
                    )
                )
            }
        }

        if (insights.isEmpty()) {
            insights.add(
                SpendInsight(
                    "Start adding transactions to get spending insights",
                    "💡",
                    InsightSeverity.NEUTRAL
                )
            )
        }

        return insights
    }
}
