package com.example.rostelecom.ui.payments

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isGone
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.rostelecom.R
import com.example.rostelecom.databinding.ItemPaymentBinding
import com.example.rostelecom.model.PaymentEntity
import com.example.rostelecom.ui.common.formatEpochMillisToRuDate
import com.example.rostelecom.ui.common.formatPaymentStatus
import com.example.rostelecom.ui.common.formatRub

class PaymentsAdapter :
    ListAdapter<PaymentEntity, PaymentsAdapter.PaymentViewHolder>(DiffCallback) {

    class PaymentViewHolder(
        private val binding: ItemPaymentBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: PaymentEntity) {
            // Дата/сумма
            binding.paymentDateTextView.text = formatEpochMillisToRuDate(item.date)
            binding.paymentAmountTextView.text = formatRub(item.amount)

            // Инвойс
            binding.paymentInvoiceTextView.text = "Счёт: ${item.invoiceNumber}"

            // Метод оплаты: сделаем по-человечески (если пустой — скрываем строку)
            val method = item.paymentMethod?.trim().orEmpty()
            val hideMethod = method.isBlank() || method.equals("unknown", true) || method.equals("null", true)

            binding.paymentMethodTextView.isGone = hideMethod
            if (!hideMethod) {
                binding.paymentMethodTextView.text = "Способ: ${humanizePaymentMethod(method)}"
            }

            // Статус: текст + chip background
            val statusText = formatPaymentStatus(item.status)
            binding.paymentStatusTextView.text = statusText

            val chipRes = if (isPaymentSuccess(item.status, statusText)) {
                R.drawable.bg_payment_chip_success
            } else {
                R.drawable.bg_payment_chip_pending
            }
            binding.paymentStatusTextView.setBackgroundResource(chipRes)
        }

        private fun isPaymentSuccess(rawStatus: String?, formatted: String): Boolean {
            val s = rawStatus?.lowercase().orEmpty()
            val f = formatted.lowercase()

            return s.contains("completed") ||
                    s.contains("paid") ||
                    s.contains("success") ||
                    f.contains("опла") ||     // "оплачен/оплачено"
                    f.contains("успеш")
        }

        private fun humanizePaymentMethod(method: String): String {
            val m = method.lowercase()
            return when {
                m.contains("card") || m.contains("visa") || m.contains("master") -> "карта"
                m.contains("sbp") || m.contains("сбп") -> "СБП"
                m.contains("cash") || m.contains("нал") -> "наличные"
                else -> method
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaymentViewHolder {
        val binding = ItemPaymentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PaymentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PaymentViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<PaymentEntity>() {
        override fun areItemsTheSame(oldItem: PaymentEntity, newItem: PaymentEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: PaymentEntity, newItem: PaymentEntity): Boolean {
            return oldItem == newItem
        }
    }
}
