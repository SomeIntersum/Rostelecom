package com.example.rostelecom.ui.usage

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.rostelecom.databinding.ItemUsageBinding
import com.example.rostelecom.model.UsageEntity
import com.example.rostelecom.ui.common.formatServiceType
import com.example.rostelecom.R
import java.util.Locale

class UsageAdapter :
    ListAdapter<UsageEntity, UsageAdapter.UsageViewHolder>(DiffCallback) {

    class UsageViewHolder(
        private val binding: ItemUsageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: UsageEntity) {
            binding.serviceNameTextView.text = formatServiceType(item.serviceType)

            // 120.0 -> 120, 120.5 -> 120.5
            val amountText = if (item.usageAmount % 1.0 == 0.0) {
                item.usageAmount.toInt().toString()
            } else {
                String.format(Locale.getDefault(), "%.2f", item.usageAmount)
            }

            binding.usageAmountTextView.text = amountText
            binding.usageUnitTextView.text = item.measurementUnit

            val t = item.serviceType.lowercase()
            val marker = when {
                t.contains("internet") -> R.drawable.bg_usage_marker_primary
                t.contains("tv") -> R.drawable.bg_usage_marker_secondary
                else -> R.drawable.bg_usage_marker_neutral
            }
            binding.usageMarker.setBackgroundResource(marker)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UsageViewHolder {
        val binding = ItemUsageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return UsageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UsageViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<UsageEntity>() {
        override fun areItemsTheSame(oldItem: UsageEntity, newItem: UsageEntity): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: UsageEntity, newItem: UsageEntity): Boolean =
            oldItem == newItem
    }
}
