package com.aronalvarenga.lembretederotinas.data.repository

import com.aronalvarenga.lembretederotinas.data.dao.ReminderDao
import com.aronalvarenga.lembretederotinas.data.model.Reminder
import com.aronalvarenga.lembretederotinas.data.model.ReminderType
import kotlinx.coroutines.flow.Flow

class ReminderRepository(private val reminderDao: ReminderDao) {
    fun getAllActiveReminders(): Flow<List<Reminder>> = reminderDao.getAllActiveReminders()
    
    fun getAllReminders(): Flow<List<Reminder>> = reminderDao.getAllReminders()
    
    suspend fun getReminderById(id: Long): Reminder? = reminderDao.getReminderById(id)
    
    suspend fun getActiveRemindersByType(type: ReminderType): List<Reminder> =
        reminderDao.getActiveRemindersByType(type)
    
    suspend fun insertReminder(reminder: Reminder): Long = reminderDao.insertReminder(reminder)
    
    suspend fun updateReminder(reminder: Reminder) = reminderDao.updateReminder(reminder)
    
    suspend fun deleteReminder(reminder: Reminder) = reminderDao.deleteReminder(reminder)
    
    suspend fun deleteReminderById(id: Long) = reminderDao.deleteReminderById(id)
}
