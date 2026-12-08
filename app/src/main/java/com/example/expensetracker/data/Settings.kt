package com.example.expensetracker.data

import android.content.Context

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    /** null = never chosen, follow the system theme */
    fun darkMode(): Boolean? = if (prefs.contains("dark")) prefs.getBoolean("dark", false) else null
    fun setDark(value: Boolean) = prefs.edit().putBoolean("dark", value).apply()

    fun budget(): Double = prefs.getString("budget", null)?.toDoubleOrNull() ?: 0.0
    fun setBudget(value: Double) = prefs.edit().putString("budget", value.toString()).apply()
}
