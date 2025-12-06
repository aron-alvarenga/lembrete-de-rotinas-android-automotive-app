package com.aronalvarenga.lembretederotinas.data.database

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.aronalvarenga.lembretederotinas.data.dao.ReminderDao
import com.aronalvarenga.lembretederotinas.data.model.Reminder

@Database(
    entities = [Reminder::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ReminderDatabase : RoomDatabase() {
    abstract fun reminderDao(): ReminderDao
    
    companion object {
        @Volatile
        private var INSTANCE: ReminderDatabase? = null
        
        fun getDatabase(context: Context): ReminderDatabase {
            return INSTANCE ?: synchronized(this) {
                try {
                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        ReminderDatabase::class.java,
                        "reminder_database"
                    )
                    .fallbackToDestructiveMigration() // Permite recriar o banco em caso de erro de migração
                    .build()
                    INSTANCE = instance
                    instance
                } catch (e: Exception) {
                    Log.e("ReminderDatabase", "Erro ao criar banco de dados", e)
                    throw e
                }
            }
        }
    }
}
