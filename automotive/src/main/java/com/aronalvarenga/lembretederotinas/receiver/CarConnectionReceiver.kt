package com.aronalvarenga.lembretederotinas.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.aronalvarenga.lembretederotinas.service.CarConnectionService

class CarConnectionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            "android.hardware.usb.action.USB_STATE" -> {
                // Quando o sistema inicia ou quando há mudança de estado USB
                // Em um ambiente real de Android Automotive, você usaria CarConnectionState
                Log.d(TAG, "Sistema iniciado ou estado USB mudou")
            }
        }
    }
    
    companion object {
        private const val TAG = "CarConnectionReceiver"
        
        fun notifyCarConnected(context: Context) {
            val intent = Intent(context, CarConnectionService::class.java).apply {
                action = CarConnectionService.ACTION_CAR_CONNECTED
            }
            context.startForegroundService(intent)
        }
        
        fun notifyCarDisconnected(context: Context) {
            val intent = Intent(context, CarConnectionService::class.java).apply {
                action = CarConnectionService.ACTION_CAR_DISCONNECTED
            }
            context.startService(intent)
        }
    }
}
