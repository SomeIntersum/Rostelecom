package com.example.rostelecom.ui.support

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isGone
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.rostelecom.R
import com.example.rostelecom.databinding.ItemTicketBinding
import com.example.rostelecom.model.TicketEntity
import com.example.rostelecom.ui.common.formatEpochMillisToRuDateTime
import com.example.rostelecom.ui.common.formatTicketStatus

class TicketsAdapter :
    ListAdapter<TicketEntity, TicketsAdapter.TicketViewHolder>(DiffCallback) {

    class TicketViewHolder(
        private val binding: ItemTicketBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: TicketEntity) {
            // Тема
            binding.ticketSubjectTextView.text = item.subject

            // Описание: если пустое — скрываем, чтобы карточка выглядела аккуратно
            val desc = item.description.orEmpty().trim()
            binding.ticketDescriptionTextView.isGone = desc.isBlank()
            if (desc.isNotBlank()) {
                binding.ticketDescriptionTextView.text = desc
            }

            // Статус: текст + chip фон
            val statusText = formatTicketStatus(item.status)
            binding.ticketStatusTextView.text = statusText

            val raw = item.status.orEmpty().lowercase()
            val chipBg = when {
                raw.contains("open") -> R.drawable.bg_ticket_chip_open
                raw.contains("progress") || raw.contains("work") || raw.contains("in_") -> R.drawable.bg_ticket_chip_progress
                raw.contains("closed") -> R.drawable.bg_ticket_chip_closed
                else -> R.drawable.bg_ticket_chip_closed
            }
            binding.ticketStatusTextView.setBackgroundResource(chipBg)

            // Дата создания
            binding.ticketDateTextView.text = formatEpochMillisToRuDateTime(item.createdAt)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TicketViewHolder {
        val binding = ItemTicketBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TicketViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TicketViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<TicketEntity>() {
        override fun areItemsTheSame(oldItem: TicketEntity, newItem: TicketEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: TicketEntity, newItem: TicketEntity): Boolean {
            return oldItem == newItem
        }
    }
}
