package com.example.spendwise.ui.screens

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.spendwise.data.model.Transaction
import com.example.spendwise.ui.theme.ExpenseRed
import com.example.spendwise.ui.theme.IncomeGreen
import com.example.spendwise.utils.TransactionCategory
import com.example.spendwise.utils.TransactionType
import com.example.spendwise.utils.DateUtils
import com.example.spendwise.viewmodel.TransactionViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionScreen(
    viewModel: TransactionViewModel,
    transactionId: Long? = null,
    onNavigateBack: () -> Unit
) {
    val editingTransaction by viewModel.editingTransaction.collectAsState()
    val isEditing = transactionId != null && transactionId > 0

    LaunchedEffect(transactionId) {
        if (isEditing && transactionId != null) {
            viewModel.loadTransactionForEditing(transactionId)
        }
    }

    var amount by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(TransactionType.Expense) }
    var selectedCategory by remember { mutableStateOf(TransactionCategory.Food) }
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var notes by remember { mutableStateOf("") }
    var showCategoryDropdown by remember { mutableStateOf(false) }
    var hasError by remember { mutableStateOf(false) }

    // Load editing transaction data
    LaunchedEffect(editingTransaction) {
        editingTransaction?.let { tx ->
            amount = tx.amount.toString()
            selectedType = if (tx.type == "Income") TransactionType.Income else TransactionType.Expense
            selectedCategory = TransactionCategory.fromDisplayName(tx.category)
            selectedDate = tx.date
            notes = tx.notes
        }
    }

    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditing) "Edit Transaction" else "Add Transaction",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.clearEditing()
                        onNavigateBack()
                    }) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Type Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TransactionType.entries.forEach { type ->
                    val isSelected = selectedType == type
                    val bgColor = when {
                        isSelected && type == TransactionType.Income -> IncomeGreen
                        isSelected && type == TransactionType.Expense -> ExpenseRed
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    val contentColor = if (isSelected) {
                        androidx.compose.ui.graphics.Color.White
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Button(
                        onClick = {
                            selectedType = type
                            // Reset category on type change
                            selectedCategory = if (type == TransactionType.Income)
                                TransactionCategory.Salary
                            else
                                TransactionCategory.Food
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = bgColor,
                            contentColor = contentColor
                        )
                    ) {
                        Icon(
                            if (type == TransactionType.Income) Icons.Rounded.ArrowUpward
                            else Icons.Rounded.ArrowDownward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(type.displayName, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Amount
            OutlinedTextField(
                value = amount,
                onValueChange = {
                    amount = it.filter { c -> c.isDigit() || c == '.' }
                    hasError = false
                },
                label = { Text("Amount") },
                leadingIcon = { Text("₹", style = MaterialTheme.typography.titleMedium) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                isError = hasError
            )

            AnimatedVisibility(visible = hasError) {
                Text(
                    text = "Please enter a valid amount",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Category
            ExposedDropdownMenuBox(
                expanded = showCategoryDropdown,
                onExpandedChange = { showCategoryDropdown = !showCategoryDropdown }
            ) {
                OutlinedTextField(
                    value = "${selectedCategory.emoji} ${selectedCategory.displayName}",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showCategoryDropdown) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = showCategoryDropdown,
                    onDismissRequest = { showCategoryDropdown = false }
                ) {
                    val categories = if (selectedType == TransactionType.Income)
                        TransactionCategory.incomeCategories()
                    else
                        TransactionCategory.expenseCategories()

                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text("${category.emoji} ${category.displayName}") },
                            onClick = {
                                selectedCategory = category
                                showCategoryDropdown = false
                            }
                        )
                    }
                }
            }

            // Date
            OutlinedTextField(
                value = DateUtils.formatDate(selectedDate),
                onValueChange = {},
                readOnly = true,
                label = { Text("Date") },
                trailingIcon = {
                    IconButton(onClick = {
                        val cal = Calendar.getInstance()
                        cal.timeInMillis = selectedDate
                        DatePickerDialog(
                            context,
                            { _, year, month, dayOfMonth ->
                                val newCal = Calendar.getInstance()
                                newCal.set(year, month, dayOfMonth)
                                selectedDate = newCal.timeInMillis
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = "Select date")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Notes
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Save button
            Button(
                onClick = {
                    val amountValue = amount.toDoubleOrNull()
                    if (amountValue == null || amountValue <= 0) {
                        hasError = true
                        return@Button
                    }

                    val transaction = Transaction(
                        id = if (isEditing) transactionId!! else 0,
                        amount = amountValue,
                        type = selectedType.displayName,
                        category = selectedCategory.displayName,
                        date = selectedDate,
                        notes = notes.trim()
                    )

                    if (isEditing) {
                        viewModel.updateTransaction(transaction)
                    } else {
                        viewModel.addTransaction(transaction)
                    }
                    viewModel.clearEditing()
                    onNavigateBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    if (isEditing) Icons.Rounded.Edit else Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (isEditing) "Update Transaction" else "Add Transaction",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
