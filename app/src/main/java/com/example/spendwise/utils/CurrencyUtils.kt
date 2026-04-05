package com.example.spendwise.utils

import java.text.NumberFormat
import java.util.Locale

object CurrencyUtils {
    private val indianFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    fun formatAmount(amount: Double): String {
        return indianFormat.format(amount)
    }

    fun formatAmountWithSign(amount: Double, isExpense: Boolean): String {
        val prefix = if (isExpense) "- " else "+ "
        return prefix + indianFormat.format(amount)
    }
}
