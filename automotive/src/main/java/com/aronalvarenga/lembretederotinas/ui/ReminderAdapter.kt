package com.aronalvarenga.lembretederotinas.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aronalvarenga.lembretederotinas.data.model.Reminder
import com.aronalvarenga.lembretederotinas.data.model.ReminderType
import com.aronalvarenga.lembretederotinas.databinding.ItemReminderBinding

class ReminderAdapter(
    private val onToggleActive: (Reminder) -> Unit,
    private val onDelete: (Reminder) -> Unit,
    private val onEdit: (Reminder) -> Unit
) : ListAdapter<Reminder, ReminderAdapter.ReminderViewHolder>(ReminderDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReminderViewHolder {
        val binding = ItemReminderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ReminderViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ReminderViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class ReminderViewHolder(
        private val binding: ItemReminderBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(reminder: Reminder) {
            binding.textViewTitle.text = reminder.title
            binding.textViewDescription.text = reminder.description.ifEmpty { "Sem descrição" }
            binding.switchActive.isChecked = reminder.isActive
            
            // Mostrar tipo de lembrete
            val typeText = when (reminder.type) {
                ReminderType.ALWAYS -> "Sempre"
                ReminderType.TIME -> {
                    val hour = String.format("%02d", reminder.hour ?: 0)
                    val minute = String.format("%02d", reminder.minute ?: 0)
                    "Horário: $hour:$minute"
                }
                ReminderType.LOCATION -> {
                    reminder.locationName ?: "Localização"
                }
            }
            binding.textViewType.text = typeText
            
            binding.switchActive.setOnCheckedChangeListener { _, _ ->
                onToggleActive(reminder)
            }
            
            binding.buttonDelete.setOnClickListener {
                onDelete(reminder)
            }
            
            binding.buttonEdit.setOnClickListener {
                onEdit(reminder)
            }
        }
    }
    
    class ReminderDiffCallback : DiffUtil.ItemCallback<Reminder>() {
        override fun areItemsTheSame(oldItem: Reminder, newItem: Reminder): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Reminder, newItem: Reminder): Boolean {
            return oldItem == newItem
        }
    }
}
