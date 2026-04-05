package com.example.spendwise.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Manages dark/light theme state across the app.
 */
class ThemeManager {
    var isDarkMode by mutableStateOf(false)

    fun toggleTheme() {
        isDarkMode = !isDarkMode
    }
}

val LocalThemeManager = compositionLocalOf { ThemeManager() }
