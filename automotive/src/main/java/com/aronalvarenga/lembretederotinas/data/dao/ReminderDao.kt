package com.aronalvarenga.lembretederotinas.data.dao

import androidx.room.*
import com.aronalvarenga.lembretederotinas.data.model.Reminder
import com.aronalvarenga.lembretederotinas.data.model.ReminderType
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders WHERE isActive = 1 ORDER BY id DESC")
    fun getAllActiveReminders(): Flow<List<Reminder>>
    
    @Query("SELECT * FROM reminders ORDER BY id DESC")
    fun getAllReminders(): Flow<List<Reminder>>
    
    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getReminderById(id: Long): Reminder?
    
    @Query("SELECT * FROM reminders WHERE isActive = 1 AND type = :type")
    suspend fun getActiveRemindersByType(type: ReminderType): List<Reminder>
    
    @Insert
    suspend fun insertReminder(reminder: Reminder): Long
    
    @Update
    suspend fun updateReminder(reminder: Reminder)
    
    @Delete
    suspend fun deleteReminder(reminder: Reminder)
    
    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminderById(id: Long)
}
