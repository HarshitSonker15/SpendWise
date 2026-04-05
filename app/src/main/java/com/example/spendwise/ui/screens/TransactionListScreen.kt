package com.example.spendwise.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.spendwise.ui.components.EmptyState
import com.example.spendwise.ui.components.TransactionCard
import com.example.spendwise.utils.TransactionCategory
import com.example.spendwise.viewmodel.TransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionListScreen(
    viewModel: TransactionViewModel,
    onAddTransaction: () -> Unit,
    onEditTransaction: (Long) -> Unit
) {
    val transactions by viewModel.transactions.collectAsState()
    val filter by viewModel.filter.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTransaction,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(bottom = 72.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Transaction")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header
            Text(
                text = "Transactions",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )

            // Search bar
            OutlinedTextField(
                value = filter.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Search transactions...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (filter.searchQuery.isNotBlank()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = filter.type == null && filter.category == null,
                        onClick = { viewModel.clearFilters() },
                        label = { Text("All") },
                        leadingIcon = if (filter.type == null && filter.category == null) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, Modifier.size(18.dp)) }
                        } else null
                    )
                }
                item {
                    FilterChip(
                        selected = filter.type == "Income",
                        onClick = {
                            viewModel.setTypeFilter(if (filter.type == "Income") null else "Income")
                        },
                        label = { Text("Income") },
                        leadingIcon = if (filter.type == "Income") {
                            { Icon(Icons.Rounded.Check, contentDescription = null, Modifier.size(18.dp)) }
                        } else null
                    )
                }
                item {
                    FilterChip(
                        selected = filter.type == "Expense",
                        onClick = {
                            viewModel.setTypeFilter(if (filter.type == "Expense") null else "Expense")
                        },
                        label = { Text("Expense") },
                        leadingIcon = if (filter.type == "Expense") {
                            { Icon(Icons.Rounded.Check, contentDescription = null, Modifier.size(18.dp)) }
                        } else null
                    )
                }
                items(TransactionCategory.entries.toList()) { category ->
                    FilterChip(
                        selected = filter.category == category.displayName,
                        onClick = {
                            viewModel.setCategoryFilter(
                                if (filter.category == category.displayName) null
                                else category.displayName
                            )
                        },
                        label = { Text("${category.emoji} ${category.displayName}") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Transaction list
            if (transactions.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        icon = Icons.Rounded.ReceiptLong,
                        title = "No transactions found",
                        subtitle = if (filter.searchQuery.isNotBlank() || filter.type != null || filter.category != null)
                            "Try adjusting your filters"
                        else
                            "Tap the + button to add your first transaction"
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 160.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(transactions, key = { it.id }) { transaction ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TransactionCard(
                                transaction = transaction,
                                onClick = { onEditTransaction(transaction.id) },
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { viewModel.deleteTransaction(transaction) }
                            ) {
                                Icon(
                                    Icons.Rounded.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
