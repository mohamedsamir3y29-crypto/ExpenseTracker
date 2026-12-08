package com.example.expensetracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.AppDatabase
import com.example.expensetracker.data.SettingsStore
import com.example.expensetracker.data.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).dao()
    private val settings = SettingsStore(app)

    val transactions = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _darkMode = MutableStateFlow(settings.darkMode())
    val darkMode: StateFlow<Boolean?> = _darkMode.asStateFlow()

    private val _budget = MutableStateFlow(settings.budget())
    val budget: StateFlow<Double> = _budget.asStateFlow()

    fun setDark(value: Boolean) { settings.setDark(value); _darkMode.value = value }
    fun setBudget(value: Double) { settings.setBudget(value); _budget.value = value }

    fun save(t: Transaction) = viewModelScope.launch { dao.upsert(t) }
    fun delete(t: Transaction) = viewModelScope.launch { dao.delete(t) }
    fun deleteAll() = viewModelScope.launch { dao.deleteAll() }
    suspend fun get(id: Long) = dao.getById(id)
}
