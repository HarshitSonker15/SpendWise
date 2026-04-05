package com.example.spendwise.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Home : Screen("home", "Home", Icons.Rounded.Home)
    data object Transactions : Screen("transactions", "Transactions", Icons.Rounded.ReceiptLong)
    data object Insights : Screen("insights", "Insights", Icons.Rounded.Insights)
    data object Goals : Screen("goals", "Goals", Icons.Rounded.Flag)
    data object AddEditTransaction : Screen("add_edit_transaction/{transactionId}", "Add Transaction", Icons.Rounded.Add) {
        fun createRoute(transactionId: Long = -1): String = "add_edit_transaction/$transactionId"
    }

    companion object {
        val bottomNavItems = listOf(Home, Transactions, Insights, Goals)
    }
}
