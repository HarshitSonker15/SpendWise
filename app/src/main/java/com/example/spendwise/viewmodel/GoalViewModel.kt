package com.example.spendwise.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendwise.data.local.SpendWiseDatabase
import com.example.spendwise.data.model.SavingsGoal
import com.example.spendwise.data.repository.SpendWiseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GoalViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SpendWiseRepository

    val allGoals: StateFlow<List<SavingsGoal>>

    private val _showDialog = MutableStateFlow(false)
    val showDialog: StateFlow<Boolean> = _showDialog.asStateFlow()

    private val _editingGoal = MutableStateFlow<SavingsGoal?>(null)
    val editingGoal: StateFlow<SavingsGoal?> = _editingGoal.asStateFlow()

    init {
        val db = SpendWiseDatabase.getDatabase(application)
        repository = SpendWiseRepository(db.transactionDao(), db.savingsGoalDao())

        allGoals = repository.allGoals
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun showAddDialog() {
        _editingGoal.value = null
        _showDialog.value = true
    }

    fun showEditDialog(goal: SavingsGoal) {
        _editingGoal.value = goal
        _showDialog.value = true
    }

    fun dismissDialog() {
        _showDialog.value = false
        _editingGoal.value = null
    }

    fun saveGoal(goal: SavingsGoal) {
        viewModelScope.launch {
            if (goal.id == 0L) {
                repository.insertGoal(goal)
            } else {
                repository.updateGoal(goal)
            }
            dismissDialog()
        }
    }

    fun deleteGoal(goal: SavingsGoal) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
        }
    }

    fun updateGoalProgress(goal: SavingsGoal, additionalAmount: Double) {
        viewModelScope.launch {
            repository.updateGoal(
                goal.copy(currentAmount = goal.currentAmount + additionalAmount)
            )
        }
    }
}
