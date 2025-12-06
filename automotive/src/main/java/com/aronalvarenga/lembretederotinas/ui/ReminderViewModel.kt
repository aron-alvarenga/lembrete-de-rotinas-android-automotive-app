package com.aronalvarenga.lembretederotinas.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aronalvarenga.lembretederotinas.data.database.ReminderDatabase
import com.aronalvarenga.lembretederotinas.data.model.Reminder
import com.aronalvarenga.lembretederotinas.data.repository.ReminderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReminderViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ReminderRepository
    
    init {
        try {
            val database = ReminderDatabase.getDatabase(application)
            repository = ReminderRepository(database.reminderDao())
        } catch (e: Exception) {
            android.util.Log.e("ReminderViewModel", "Erro ao inicializar ViewModel", e)
            throw e
        }
    }
    
    val allReminders = repository.getAllReminders()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    fun insertReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.insertReminder(reminder)
        }
    }
    
    fun updateReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.updateReminder(reminder)
        }
    }
    
    fun deleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
        }
    }
}
