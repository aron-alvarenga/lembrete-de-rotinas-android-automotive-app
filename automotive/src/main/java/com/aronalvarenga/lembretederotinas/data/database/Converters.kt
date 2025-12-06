package com.aronalvarenga.lembretederotinas.data.database

import androidx.room.TypeConverter
import com.aronalvarenga.lembretederotinas.data.model.ReminderType

class Converters {
    @TypeConverter
    fun fromReminderType(value: ReminderType): String {
        return value.name
    }
    
    @TypeConverter
    fun toReminderType(value: String): ReminderType {
        return ReminderType.valueOf(value)
    }
    
    @TypeConverter
    fun fromIntList(value: List<Int>?): String? {
        return value?.joinToString(",")
    }
    
    @TypeConverter
    fun toIntList(value: String?): List<Int>? {
        if (value.isNullOrBlank()) return null
        return try {
            value.split(",").mapNotNull { it.trim().toIntOrNull() }
        } catch (e: Exception) {
            null
        }
    }
}
