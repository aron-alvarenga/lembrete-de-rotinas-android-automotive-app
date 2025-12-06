package com.aronalvarenga.lembretederotinas.service

import android.content.Context
import android.location.Location
import com.aronalvarenga.lembretederotinas.data.model.Reminder
import com.aronalvarenga.lembretederotinas.data.model.ReminderType
import com.aronalvarenga.lembretederotinas.data.repository.ReminderRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class ReminderManager(
    private val context: Context,
    private val repository: ReminderRepository,
    private val notificationService: NotificationService
) {
    
    suspend fun checkAndShowReminders(currentLocation: Location? = null): Int {
        val activeReminders = repository.getActiveRemindersByType(ReminderType.ALWAYS)
        val timeReminders = repository.getActiveRemindersByType(ReminderType.TIME)
        val locationReminders = repository.getActiveRemindersByType(ReminderType.LOCATION)
        
        val remindersToShow = mutableListOf<String>()
        
        // Lembretes que sempre devem ser mostrados
        activeReminders.forEach { reminder ->
            remindersToShow.add(reminder.title)
        }
        
        // Verificar lembretes baseados em horário
        val currentTime = Calendar.getInstance()
        val currentHour = currentTime.get(Calendar.HOUR_OF_DAY)
        val currentMinute = currentTime.get(Calendar.MINUTE)
        val currentDayOfWeek = currentTime.get(Calendar.DAY_OF_WEEK) - 1 // Ajustar para 0-6
        
        timeReminders.forEach { reminder ->
            if (shouldShowTimeReminder(reminder, currentHour, currentMinute, currentDayOfWeek)) {
                remindersToShow.add(reminder.title)
            }
        }
        
        // Verificar lembretes baseados em localização
        if (currentLocation != null) {
            locationReminders.forEach { reminder ->
                if (shouldShowLocationReminder(reminder, currentLocation)) {
                    remindersToShow.add(reminder.title)
                }
            }
        }
        
        // Mostrar notificações
        if (remindersToShow.isNotEmpty()) {
            if (remindersToShow.size == 1) {
                notificationService.showReminderNotification(
                    "Lembrete",
                    remindersToShow[0]
                )
            } else {
                notificationService.showMultipleRemindersNotification(remindersToShow)
            }
        }
        
        return remindersToShow.size
    }
    
    private fun shouldShowTimeReminder(
        reminder: Reminder,
        currentHour: Int,
        currentMinute: Int,
        currentDayOfWeek: Int
    ): Boolean {
        val reminderHour = reminder.hour ?: return false
        val reminderMinute = reminder.minute ?: return false
        val daysOfWeek = reminder.daysOfWeek ?: return false
        
        // Verificar se é o dia da semana correto
        if (!daysOfWeek.contains(currentDayOfWeek)) {
            return false
        }
        
        // Verificar se está dentro da janela de tempo (15 minutos antes ou depois)
        val reminderTimeInMinutes = reminderHour * 60 + reminderMinute
        val currentTimeInMinutes = currentHour * 60 + currentMinute
        val timeDifference = Math.abs(currentTimeInMinutes - reminderTimeInMinutes)
        
        return timeDifference <= 15 // 15 minutos de tolerância
    }
    
    private fun shouldShowLocationReminder(
        reminder: Reminder,
        currentLocation: Location
    ): Boolean {
        val reminderLat = reminder.latitude ?: return false
        val reminderLng = reminder.longitude ?: return false
        val radius = reminder.radiusMeters ?: 100 // Default 100 metros
        
        val reminderLocation = Location("reminder").apply {
            latitude = reminderLat
            longitude = reminderLng
        }
        
        val distance = currentLocation.distanceTo(reminderLocation)
        return distance <= radius
    }
}
