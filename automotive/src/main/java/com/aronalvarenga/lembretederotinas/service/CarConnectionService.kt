package com.aronalvarenga.lembretederotinas.service

import android.content.Intent
import android.location.Location
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import com.aronalvarenga.lembretederotinas.R
import com.aronalvarenga.lembretederotinas.data.database.ReminderDatabase
import com.aronalvarenga.lembretederotinas.data.repository.ReminderRepository
import com.aronalvarenga.lembretederotinas.service.NotificationService
import com.google.android.gms.location.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CarConnectionService : LifecycleService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var reminderManager: ReminderManager
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var locationCallback: LocationCallback? = null
    private var hasShownReminders = false
    
    override fun onCreate() {
        super.onCreate()
        try {
            val database = ReminderDatabase.getDatabase(applicationContext)
            val repository = ReminderRepository(database.reminderDao())
            val notificationService = NotificationService(applicationContext)
            reminderManager = ReminderManager(applicationContext, repository, notificationService)
            
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
            
            startForegroundService()
            setupLocationUpdates()
        } catch (e: Exception) {
            Log.e(TAG, "Erro no onCreate do serviço", e)
            stopSelf()
        }
    }
    
    private fun startForegroundService() {
        try {
            val notification = NotificationCompat.Builder(applicationContext, NotificationService.CHANNEL_ID)
                .setContentTitle("Lembrete de Rotinas")
                .setContentText("Monitorando lembretes...")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build()
            
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                startForeground(1, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
            } else {
                startForeground(1, notification)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao iniciar foreground service", e)
            throw e
        }
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        
        when (intent?.action) {
            ACTION_CAR_CONNECTED -> {
                Log.d(TAG, "Carro conectado - verificando lembretes")
                hasShownReminders = false
                checkReminders()
            }
            ACTION_CAR_DISCONNECTED -> {
                Log.d(TAG, "Carro desconectado")
                hasShownReminders = false
            }
        }
        
        return START_STICKY
    }
    
    private fun setupLocationUpdates() {
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            10000L // 10 segundos
        ).apply {
            setMaxUpdateDelayMillis(30000L)
        }.build()
        
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let { location ->
                    if (!hasShownReminders) {
                        checkReminders(location)
                    }
                }
            }
        }
        
        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback!!,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            Log.e(TAG, "Erro ao solicitar atualizações de localização", e)
        }
    }
    
    private fun checkReminders(location: Location? = null) {
        serviceScope.launch {
            try {
                val count = reminderManager.checkAndShowReminders(location)
                Log.d(TAG, "Lembretes verificados: $count encontrado(s)")
                hasShownReminders = true
            } catch (e: Exception) {
                Log.e(TAG, "Erro ao verificar lembretes", e)
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
        }
    }
    
    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }
    
    companion object {
        private const val TAG = "CarConnectionService"
        const val ACTION_CAR_CONNECTED = "com.aronalvarenga.lembretederotinas.CAR_CONNECTED"
        const val ACTION_CAR_DISCONNECTED = "com.aronalvarenga.lembretederotinas.CAR_DISCONNECTED"
    }
}
