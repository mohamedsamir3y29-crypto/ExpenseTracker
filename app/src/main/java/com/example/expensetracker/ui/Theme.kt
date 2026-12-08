package com.example.expensetracker.ui

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import java.util.Locale

val LocalDark = compositionLocalOf { false }

/** Brand green / expense red: a brighter shade is used on dark backgrounds. */
val Green: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalDark.current) Color(0xFF4CAF50) else Color(0xFF1B7F2E)

val Red: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalDark.current) Color(0xFFEF5350) else Color(0xFFE53935)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF1B7F2E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEAF6EC),
    onPrimaryContainer = Color(0xFF0E3B16),
    background = Color.White,
    surface = Color.White
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1B3A22),
    onPrimaryContainer = Color(0xFFE8F5E9),
    background = Color(0xFF121212),
    surface = Color(0xFF121212)
)

@Composable
fun ExpenseTheme(dark: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDark provides dark) {
        MaterialTheme(colorScheme = if (dark) DarkScheme else LightScheme, content = content)
    }
}

fun Double.egp(): String = "EGP " + String.format(Locale.US, "%,.2f", this)
