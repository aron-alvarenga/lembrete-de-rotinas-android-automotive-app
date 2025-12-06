package com.aronalvarenga.lembretederotinas.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val type: ReminderType,
    val isActive: Boolean = true,
    // Para tipo TIME
    val hour: Int? = null,
    val minute: Int? = null,
    val daysOfWeek: List<Int>? = null, // 0 = Domingo, 6 = Sábado
    // Para tipo LOCATION
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationName: String? = null,
    val radiusMeters: Int? = null // Raio em metros para considerar "próximo"
)
