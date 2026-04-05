package com.example.spendwise.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.spendwise.data.model.SavingsGoal
import com.example.spendwise.ui.components.EmptyState
import com.example.spendwise.ui.components.GoalProgressCard
import com.example.spendwise.utils.DateUtils
import com.example.spendwise.viewmodel.GoalViewModel

@Composable
fun GoalScreen(viewModel: GoalViewModel) {
    val goals by viewModel.allGoals.collectAsState()
    val showDialog by viewModel.showDialog.collectAsState()
    val editingGoal by viewModel.editingGoal.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Goals",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            text = "Track your savings progress",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FloatingActionButton(
                        onClick = { viewModel.showAddDialog() },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Goal")
                    }
                }
            }

            if (goals.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Rounded.Flag,
                        title = "No savings goals yet",
                        subtitle = "Tap the + button to set your first savings goal"
                    )
                }
            } else {
                items(goals, key = { it.id }) { goal ->
                    GoalProgressCard(
                        goal = goal,
                        onEdit = { viewModel.showEditDialog(goal) },
                        onDelete = { viewModel.deleteGoal(goal) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        // Add/Edit Goal Dialog
        if (showDialog) {
            GoalDialog(
                goal = editingGoal,
                onDismiss = { viewModel.dismissDialog() },
                onSave = { viewModel.saveGoal(it) }
            )
        }
    }
}

@Composable
fun GoalDialog(
    goal: SavingsGoal?,
    onDismiss: () -> Unit,
    onSave: (SavingsGoal) -> Unit
) {
    val isEditing = goal != null

    var name by remember { mutableStateOf(goal?.name ?: "") }
    var targetAmount by remember { mutableStateOf(goal?.targetAmount?.toString() ?: "") }
    var currentAmount by remember { mutableStateOf(goal?.currentAmount?.toString() ?: "0") }
    var month by remember { mutableIntStateOf(goal?.month ?: DateUtils.getCurrentMonth()) }
    var year by remember { mutableIntStateOf(goal?.year ?: DateUtils.getCurrentYear()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditing) "Edit Goal" else "New Savings Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Goal Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = targetAmount,
                    onValueChange = { targetAmount = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Target Amount (₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                if (isEditing) {
                    OutlinedTextField(
                        value = currentAmount,
                        onValueChange = { currentAmount = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Saved Amount (₹)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = month.toString(),
                        onValueChange = {
                            it.toIntOrNull()?.let { m ->
                                if (m in 1..12) month = m
                            }
                        },
                        label = { Text("Month") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = year.toString(),
                        onValueChange = {
                            it.toIntOrNull()?.let { y ->
                                if (y in 2020..2100) year = y
                            }
                        },
                        label = { Text("Year") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = targetAmount.toDoubleOrNull() ?: return@Button
                    val current = currentAmount.toDoubleOrNull() ?: 0.0
                    if (name.isBlank() || target <= 0) return@Button
                    onSave(
                        SavingsGoal(
                            id = goal?.id ?: 0,
                            name = name.trim(),
                            targetAmount = target,
                            currentAmount = current,
                            month = month,
                            year = year
                        )
                    )
                },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(if (isEditing) "Update" else "Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
