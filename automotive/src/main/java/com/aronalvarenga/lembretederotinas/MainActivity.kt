package com.aronalvarenga.lembretederotinas

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.aronalvarenga.lembretederotinas.data.database.ReminderDatabase
import com.aronalvarenga.lembretederotinas.data.model.Reminder
import com.aronalvarenga.lembretederotinas.data.model.ReminderType
import com.aronalvarenga.lembretederotinas.data.repository.ReminderRepository
import com.aronalvarenga.lembretederotinas.databinding.ActivityMainBinding
import com.aronalvarenga.lembretederotinas.receiver.CarConnectionReceiver
import com.aronalvarenga.lembretederotinas.service.CarConnectionService
import com.aronalvarenga.lembretederotinas.service.NotificationService
import com.aronalvarenga.lembretederotinas.service.ReminderManager
import com.aronalvarenga.lembretederotinas.ui.ReminderAdapter
import com.aronalvarenga.lembretederotinas.ui.ReminderViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.util.Calendar

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: ReminderViewModel by viewModels()
    private lateinit var reminderAdapter: ReminderAdapter
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.all { it.value }
        if (allGranted) {
            Toast.makeText(this, "Permissões concedidas", Toast.LENGTH_SHORT).show()
            // Iniciar serviço após permissões concedidas
            startCarService()
        } else {
            Toast.makeText(this, "Permissões necessárias para localização", Toast.LENGTH_LONG).show()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)
            
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
            
            setupRecyclerView()
            setupObservers()
            setupClickListeners()
            
            checkPermissions()
            
            // Iniciar serviço quando a activity é criada (simulando conexão do carro)
            // Só iniciar após verificar permissões
            if (hasLocationPermissions()) {
                startCarService()
            }
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Erro no onCreate", e)
            Toast.makeText(this, "Erro ao inicializar aplicativo: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }
    
    private fun hasLocationPermissions(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    private fun setupRecyclerView() {
        reminderAdapter = ReminderAdapter(
            onToggleActive = { reminder ->
                lifecycleScope.launch {
                    viewModel.updateReminder(reminder.copy(isActive = !reminder.isActive))
                }
            },
            onDelete = { reminder ->
                showDeleteConfirmation(reminder)
            },
            onEdit = { reminder ->
                showEditReminderDialog(reminder)
            }
        )
        
        binding.recyclerViewReminders.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = reminderAdapter
        }
    }
    
    private fun setupObservers() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allReminders.collect { reminders ->
                    reminderAdapter.submitList(reminders)
                }
            }
        }
    }
    
    private fun setupClickListeners() {
        binding.fabAddReminder.setOnClickListener {
            showAddReminderDialog()
        }
        
        binding.buttonTestNotification.setOnClickListener {
            testNotifications()
        }
    }
    
    private fun checkPermissions() {
        val permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.POST_NOTIFICATIONS
        )
        
        val permissionsToRequest = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        
        if (permissionsToRequest.isNotEmpty()) {
            requestPermissionLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }
    
    private fun testNotifications() {
        Toast.makeText(this, "Verificando lembretes...", Toast.LENGTH_SHORT).show()
        
        // Obter repositório diretamente
        val database = ReminderDatabase.getDatabase(applicationContext)
        val repository = ReminderRepository(database.reminderDao())
        val notificationService = NotificationService(applicationContext)
        val reminderManager = ReminderManager(applicationContext, repository, notificationService)
        
        // Tentar obter localização atual se tiver permissão
        if (hasLocationPermissions()) {
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    lifecycleScope.launch {
                    try {
                        val count = reminderManager.checkAndShowReminders(location)
                        Toast.makeText(
                            this@MainActivity,
                            if (count > 0) "$count lembrete(s) encontrado(s)!" else "Nenhum lembrete ativo no momento",
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (e: Exception) {
                        android.util.Log.e("MainActivity", "Erro ao verificar lembretes", e)
                        Toast.makeText(
                            this@MainActivity,
                            "Erro ao verificar lembretes",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    }
                }.addOnFailureListener { exception ->
                    lifecycleScope.launch {
                        try {
                            val count = reminderManager.checkAndShowReminders(null)
                            Toast.makeText(
                                this@MainActivity,
                                if (count > 0) "$count lembrete(s) encontrado(s)!" else "Nenhum lembrete ativo no momento",
                                Toast.LENGTH_SHORT
                            ).show()
                        } catch (e: Exception) {
                            android.util.Log.e("MainActivity", "Erro ao verificar lembretes", e)
                            Toast.makeText(
                                this@MainActivity,
                                "Erro ao verificar lembretes",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            } catch (e: SecurityException) {
                lifecycleScope.launch {
                    try {
                        reminderManager.checkAndShowReminders(null)
                        Toast.makeText(
                            this@MainActivity,
                            "Lembretes verificados (sem permissão de localização)",
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (ex: Exception) {
                        android.util.Log.e("MainActivity", "Erro ao verificar lembretes", ex)
                        Toast.makeText(
                            this@MainActivity,
                            "Erro ao verificar lembretes",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        } else {
            // Sem permissão de localização, verificar apenas lembretes que não precisam de localização
            lifecycleScope.launch {
                try {
                    val count = reminderManager.checkAndShowReminders(null)
                    Toast.makeText(
                        this@MainActivity,
                        if (count > 0) "$count lembrete(s) encontrado(s)!" else "Nenhum lembrete ativo no momento",
                        Toast.LENGTH_SHORT
                    ).show()
                } catch (e: Exception) {
                    android.util.Log.e("MainActivity", "Erro ao verificar lembretes", e)
                    Toast.makeText(
                        this@MainActivity,
                        "Erro ao verificar lembretes: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
    
    private fun startCarService() {
        try {
            val intent = Intent(this, CarConnectionService::class.java).apply {
                action = CarConnectionService.ACTION_CAR_CONNECTED
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Erro ao iniciar serviço", e)
            Toast.makeText(this, "Erro ao iniciar serviço: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showAddReminderDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_reminder, null)
        val titleInput = dialogView.findViewById<TextInputEditText>(R.id.editTextTitle)
        val descriptionInput = dialogView.findViewById<TextInputEditText>(R.id.editTextDescription)
        
        MaterialAlertDialogBuilder(this)
            .setTitle("Novo Lembrete")
            .setView(dialogView)
            .setPositiveButton("Adicionar") { _, _ ->
                val title = titleInput?.text?.toString() ?: ""
                if (title.isNotEmpty()) {
                    showReminderTypeDialog(title, descriptionInput?.text?.toString() ?: "")
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun showReminderTypeDialog(title: String, description: String) {
        val types = arrayOf("Sempre", "Por Horário", "Por Localização")
        var selectedIndex = 0
        
        MaterialAlertDialogBuilder(this)
            .setTitle("Selecione o tipo de lembrete")
            .setSingleChoiceItems(types, 0) { _, which ->
                selectedIndex = which
            }
            .setPositiveButton("Continuar") { _, _ ->
                when (selectedIndex) {
                    0 -> {
                        // Sempre
                        val reminder = Reminder(
                            title = title,
                            description = description,
                            type = ReminderType.ALWAYS
                        )
                        lifecycleScope.launch {
                            viewModel.insertReminder(reminder)
                        }
                    }
                    1 -> {
                        // Por Horário
                        showTimeReminderDialog(title, description)
                    }
                    2 -> {
                        // Por Localização
                        showLocationReminderDialog(title, description)
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun showTimeReminderDialog(title: String, description: String, existingReminder: Reminder? = null) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_time_reminder, null)
        val hourInput = dialogView.findViewById<TextInputEditText>(R.id.editTextHour)
        val minuteInput = dialogView.findViewById<TextInputEditText>(R.id.editTextMinute)
        
        // Preencher com valores existentes se estiver editando
        existingReminder?.let {
            hourInput?.setText(it.hour?.toString() ?: "")
            minuteInput?.setText(it.minute?.toString() ?: "")
        }
        
        MaterialAlertDialogBuilder(this)
            .setTitle(if (existingReminder != null) "Editar Lembrete por Horário" else "Lembrete por Horário")
            .setView(dialogView)
            .setPositiveButton(if (existingReminder != null) "Salvar" else "Adicionar") { _, _ ->
                val hour = hourInput?.text?.toString()?.toIntOrNull() ?: 0
                val minute = minuteInput?.text?.toString()?.toIntOrNull() ?: 0
                
                if (hour in 0..23 && minute in 0..59) {
                    // Mostrar seleção de dias da semana
                    showDaysOfWeekDialog(title, description, hour, minute, existingReminder)
                } else {
                    Toast.makeText(this, "Horário inválido", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun showDaysOfWeekDialog(
        title: String,
        description: String,
        hour: Int,
        minute: Int,
        existingReminder: Reminder? = null
    ) {
        val days = arrayOf("Domingo", "Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado")
        val selectedDays = booleanArrayOf(false, false, false, false, false, false, false)
        
        // Preencher com dias existentes se estiver editando
        existingReminder?.daysOfWeek?.forEach { day ->
            if (day in 0..6) {
                selectedDays[day] = true
            }
        }
        
        MaterialAlertDialogBuilder(this)
            .setTitle("Selecione os dias")
            .setMultiChoiceItems(days, selectedDays) { _, which, isChecked ->
                selectedDays[which] = isChecked
            }
            .setPositiveButton("OK") { _, _ ->
                val daysOfWeek = selectedDays.withIndex()
                    .filter { it.value }
                    .map { it.index }
                
                if (daysOfWeek.isNotEmpty()) {
                    val reminder = if (existingReminder != null) {
                        existingReminder.copy(
                            title = title,
                            description = description,
                            type = ReminderType.TIME,
                            hour = hour,
                            minute = minute,
                            daysOfWeek = daysOfWeek
                        )
                    } else {
                        Reminder(
                            title = title,
                            description = description,
                            type = ReminderType.TIME,
                            hour = hour,
                            minute = minute,
                            daysOfWeek = daysOfWeek
                        )
                    }
                    lifecycleScope.launch {
                        if (existingReminder != null) {
                            viewModel.updateReminder(reminder)
                        } else {
                            viewModel.insertReminder(reminder)
                        }
                    }
                } else {
                    Toast.makeText(this, "Selecione pelo menos um dia", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun showLocationReminderDialog(title: String, description: String, existingReminder: Reminder? = null) {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Toast.makeText(this, "Permissão de localização necessária", Toast.LENGTH_LONG).show()
            return
        }
        
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    val reminder = if (existingReminder != null) {
                        existingReminder.copy(
                            title = title,
                            description = description,
                            type = ReminderType.LOCATION,
                            latitude = location.latitude,
                            longitude = location.longitude,
                            locationName = existingReminder.locationName ?: "Localização atual",
                            radiusMeters = existingReminder.radiusMeters ?: 100,
                            hour = null,
                            minute = null,
                            daysOfWeek = null
                        )
                    } else {
                        Reminder(
                            title = title,
                            description = description,
                            type = ReminderType.LOCATION,
                            latitude = location.latitude,
                            longitude = location.longitude,
                            locationName = "Localização atual",
                            radiusMeters = 100
                        )
                    }
                    lifecycleScope.launch {
                        if (existingReminder != null) {
                            viewModel.updateReminder(reminder)
                            Toast.makeText(
                                this@MainActivity,
                                "Lembrete atualizado com a localização atual",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            viewModel.insertReminder(reminder)
                            Toast.makeText(
                                this@MainActivity,
                                "Lembrete adicionado na localização atual",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                } else {
                    Toast.makeText(this, "Não foi possível obter a localização", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: SecurityException) {
            Toast.makeText(this, "Erro ao obter localização", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showEditReminderDialog(reminder: Reminder) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_reminder, null)
        val titleInput = dialogView.findViewById<TextInputEditText>(R.id.editTextTitle)
        val descriptionInput = dialogView.findViewById<TextInputEditText>(R.id.editTextDescription)
        
        titleInput?.setText(reminder.title)
        descriptionInput?.setText(reminder.description)
        
        MaterialAlertDialogBuilder(this)
            .setTitle("Editar Lembrete")
            .setView(dialogView)
            .setPositiveButton("Salvar") { _, _ ->
                val title = titleInput?.text?.toString() ?: ""
                if (title.isNotEmpty()) {
                    lifecycleScope.launch {
                        viewModel.updateReminder(
                            reminder.copy(
                                title = title,
                                description = descriptionInput?.text?.toString() ?: ""
                            )
                        )
                    }
                }
            }
            .setNeutralButton("Alterar Tipo") { _, _ ->
                showEditReminderTypeDialog(reminder)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun showEditReminderTypeDialog(reminder: Reminder) {
        val types = arrayOf("Sempre", "Por Horário", "Por Localização")
        var selectedIndex = when (reminder.type) {
            ReminderType.ALWAYS -> 0
            ReminderType.TIME -> 1
            ReminderType.LOCATION -> 2
        }
        
        MaterialAlertDialogBuilder(this)
            .setTitle("Alterar tipo de lembrete")
            .setSingleChoiceItems(types, selectedIndex) { _, which ->
                selectedIndex = which
            }
            .setPositiveButton("Alterar") { _, _ ->
                when (selectedIndex) {
                    0 -> {
                        // Sempre
                        lifecycleScope.launch {
                            viewModel.updateReminder(
                                reminder.copy(
                                    type = ReminderType.ALWAYS,
                                    hour = null,
                                    minute = null,
                                    daysOfWeek = null,
                                    latitude = null,
                                    longitude = null,
                                    locationName = null,
                                    radiusMeters = null
                                )
                            )
                        }
                    }
                    1 -> {
                        // Por Horário - se já tem horário, editar, senão criar novo
                        if (reminder.type == ReminderType.TIME && reminder.hour != null && reminder.minute != null) {
                            showTimeReminderDialog(reminder.title, reminder.description, reminder)
                        } else {
                            showTimeReminderDialog(reminder.title, reminder.description, reminder)
                        }
                    }
                    2 -> {
                        // Por Localização - se já tem localização, editar, senão criar novo
                        if (reminder.type == ReminderType.LOCATION && reminder.latitude != null && reminder.longitude != null) {
                            showLocationReminderDialog(reminder.title, reminder.description, reminder)
                        } else {
                            showLocationReminderDialog(reminder.title, reminder.description, reminder)
                        }
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun showDeleteConfirmation(reminder: Reminder) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Excluir Lembrete")
            .setMessage("Tem certeza que deseja excluir \"${reminder.title}\"?")
            .setPositiveButton("Excluir") { _, _ ->
                lifecycleScope.launch {
                    viewModel.deleteReminder(reminder)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
