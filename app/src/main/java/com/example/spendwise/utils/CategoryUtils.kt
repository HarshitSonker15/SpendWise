package com.example.spendwise.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class TransactionType(val displayName: String) {
    Income("Income"),
    Expense("Expense")
}

enum class TransactionCategory(
    val displayName: String,
    val emoji: String,
    val icon: ImageVector,
    val color: Color
) {
    Food("Food & Dining", "🍔", Icons.Rounded.Fastfood, Color(0xFFFF6B6B)),
    Transport("Transport", "🚗", Icons.Rounded.DirectionsCar, Color(0xFF4ECDC4)),
    Shopping("Shopping", "🛍️", Icons.Rounded.ShoppingBag, Color(0xFFFFBE0B)),
    Bills("Bills & Utilities", "📄", Icons.Rounded.Receipt, Color(0xFFFF006E)),
    Entertainment("Entertainment", "🎬", Icons.Rounded.Movie, Color(0xFF8338EC)),
    Health("Health", "💊", Icons.Rounded.LocalHospital, Color(0xFF06D6A0)),
    Education("Education", "📚", Icons.Rounded.School, Color(0xFF118AB2)),
    Salary("Salary", "💰", Icons.Rounded.AccountBalance, Color(0xFF2EC4B6)),
    Investment("Investment", "📈", Icons.Rounded.TrendingUp, Color(0xFF3A86FF)),
    Other("Other", "📌", Icons.Rounded.MoreHoriz, Color(0xFF9B9B9B));

    companion object {
        fun fromDisplayName(name: String): TransactionCategory {
            return entries.find { it.displayName == name } ?: Other
        }

        fun expenseCategories(): List<TransactionCategory> {
            return listOf(Food, Transport, Shopping, Bills, Entertainment, Health, Education, Other)
        }

        fun incomeCategories(): List<TransactionCategory> {
            return listOf(Salary, Investment, Other)
        }
    }
}
