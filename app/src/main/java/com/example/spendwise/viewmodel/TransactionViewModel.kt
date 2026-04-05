package com.example.spendwise.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendwise.data.local.SpendWiseDatabase
import com.example.spendwise.data.model.Transaction
import com.example.spendwise.data.repository.SpendWiseRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class TransactionFilter(
    val type: String? = null,
    val category: String? = null,
    val searchQuery: String = ""
)

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SpendWiseRepository

    private val _filter = MutableStateFlow(TransactionFilter())
    val filter: StateFlow<TransactionFilter> = _filter.asStateFlow()

    val transactions: StateFlow<List<Transaction>>

    private val _editingTransaction = MutableStateFlow<Transaction?>(null)
    val editingTransaction: StateFlow<Transaction?> = _editingTransaction.asStateFlow()

    init {
        val db = SpendWiseDatabase.getDatabase(application)
        repository = SpendWiseRepository(db.transactionDao(), db.savingsGoalDao())

        transactions = _filter.flatMapLatest { filter ->
            when {
                filter.searchQuery.isNotBlank() ->
                    repository.searchTransactions(filter.searchQuery)
                filter.type != null && filter.category != null ->
                    repository.allTransactions.map { list ->
                        list.filter { it.type == filter.type && it.category == filter.category }
                    }
                filter.type != null ->
                    repository.getTransactionsByType(filter.type)
                filter.category != null ->
                    repository.getTransactionsByCategory(filter.category)
                else ->
                    repository.allTransactions
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun setTypeFilter(type: String?) {
        _filter.update { it.copy(type = type) }
    }

    fun setCategoryFilter(category: String?) {
        _filter.update { it.copy(category = category) }
    }

    fun setSearchQuery(query: String) {
        _filter.update { it.copy(searchQuery = query) }
    }

    fun clearFilters() {
        _filter.value = TransactionFilter()
    }

    fun addTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.insertTransaction(transaction)
        }
    }

    fun updateTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.updateTransaction(transaction)
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    fun loadTransactionForEditing(id: Long) {
        viewModelScope.launch {
            _editingTransaction.value = repository.getTransactionById(id)
        }
    }

    fun clearEditing() {
        _editingTransaction.value = null
    }
}
