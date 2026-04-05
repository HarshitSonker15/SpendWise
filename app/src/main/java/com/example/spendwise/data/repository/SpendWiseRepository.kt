package com.example.spendwise.data.repository

import com.example.spendwise.data.local.SavingsGoalDao
import com.example.spendwise.data.local.TransactionDao
import com.example.spendwise.data.model.SavingsGoal
import com.example.spendwise.data.model.Transaction
import kotlinx.coroutines.flow.Flow

class SpendWiseRepository(
    private val transactionDao: TransactionDao,
    private val savingsGoalDao: SavingsGoalDao
) {
    // Transaction operations
    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()
    val totalIncome: Flow<Double> = transactionDao.getTotalIncome()
    val totalExpenses: Flow<Double> = transactionDao.getTotalExpenses()

    fun getTransactionsByType(type: String): Flow<List<Transaction>> =
        transactionDao.getTransactionsByType(type)

    fun getTransactionsByCategory(category: String): Flow<List<Transaction>> =
        transactionDao.getTransactionsByCategory(category)

    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<Transaction>> =
        transactionDao.getTransactionsByDateRange(startDate, endDate)

    fun searchTransactions(query: String): Flow<List<Transaction>> =
        transactionDao.searchTransactions(query)

    fun getExpensesBetween(startDate: Long, endDate: Long): Flow<Double> =
        transactionDao.getExpensesBetween(startDate, endDate)

    fun getExpenseTransactionsBetween(startDate: Long, endDate: Long): Flow<List<Transaction>> =
        transactionDao.getExpenseTransactionsBetween(startDate, endDate)

    suspend fun getTransactionById(id: Long): Transaction? =
        transactionDao.getTransactionById(id)

    suspend fun insertTransaction(transaction: Transaction): Long =
        transactionDao.insertTransaction(transaction)

    suspend fun updateTransaction(transaction: Transaction) =
        transactionDao.updateTransaction(transaction)

    suspend fun deleteTransaction(transaction: Transaction) =
        transactionDao.deleteTransaction(transaction)

    suspend fun deleteTransactionById(id: Long) =
        transactionDao.deleteTransactionById(id)

    // Savings Goal operations
    val allGoals: Flow<List<SavingsGoal>> = savingsGoalDao.getAllGoals()

    fun getGoalByMonthYear(month: Int, year: Int): Flow<SavingsGoal?> =
        savingsGoalDao.getGoalByMonthYear(month, year)

    suspend fun getGoalById(id: Long): SavingsGoal? =
        savingsGoalDao.getGoalById(id)

    suspend fun insertGoal(goal: SavingsGoal): Long =
        savingsGoalDao.insertGoal(goal)

    suspend fun updateGoal(goal: SavingsGoal) =
        savingsGoalDao.updateGoal(goal)

    suspend fun deleteGoal(goal: SavingsGoal) =
        savingsGoalDao.deleteGoal(goal)
}
