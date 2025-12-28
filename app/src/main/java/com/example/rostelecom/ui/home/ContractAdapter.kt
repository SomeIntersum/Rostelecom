package com.example.rostelecom.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.rostelecom.databinding.ItemContractBinding
import com.example.rostelecom.model.ContractEntity

/**
 * Adapter для списка договоров на главном экране.
 *
 * Берёт список ContractEntity и отображает их в RecyclerView.
 */
class ContractAdapter(
    // Колбэк, который HomeFragment передаёт для обработки клика по договору
    private val onContractClick: (ContractEntity) -> Unit
) : ListAdapter<ContractEntity, ContractAdapter.ContractViewHolder>(DiffCallback) {

    /**
     * ViewHolder хранит ссылки на View из item_contract.xml
     * через сгенерированный класс ItemContractBinding.
     */
    class ContractViewHolder(
        private val binding: ItemContractBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        /**
         * Привязываем данные одного договора к элементу списка.
         */
        fun bind(item: ContractEntity, onClick: (ContractEntity) -> Unit) {
            // Номер договора
            binding.contractNumberTextView.text = item.contractNumber
            // Адрес подключения
            binding.addressTextView.text = item.address
            // Статус договора (например: Активен / Приостановлен)
            binding.statusTextView.text = item.status

            // Обработчик клика по всей строке
            binding.root.setOnClickListener {
                onClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContractViewHolder {
        // Создаём binding для item_contract.xml
        val binding = ItemContractBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ContractViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ContractViewHolder, position: Int) {
        // Получаем текущий элемент и передаём его во ViewHolder
        val item = getItem(position)
        holder.bind(item, onContractClick)
    }

    /**
     * DiffUtil нужен ListAdapter'у, чтобы понимать, какие элементы изменились.
     * Это делает обновление списка эффективным.
     */
    companion object DiffCallback : DiffUtil.ItemCallback<ContractEntity>() {
        override fun areItemsTheSame(oldItem: ContractEntity, newItem: ContractEntity): Boolean {
            // Считаем, что договор тот же, если совпал его первичный ключ id
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ContractEntity, newItem: ContractEntity): Boolean {
            // Содержимое совпадает, если все поля равны
            return oldItem == newItem
        }
    }
}
