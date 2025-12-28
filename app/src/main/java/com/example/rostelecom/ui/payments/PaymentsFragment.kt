package com.example.rostelecom.ui.payments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rostelecom.databinding.FragmentPaymentsBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.time.YearMonth


@AndroidEntryPoint
class PaymentsFragment : Fragment() {

    // ViewBinding для fragment_payments.xml
    private var _binding: FragmentPaymentsBinding? = null
    private val binding get() = _binding!!

    // ViewModel экрана платежей
    private val paymentsViewModel: PaymentsViewModel by viewModels()

    // Adapter для списка платежей
    private lateinit var paymentsAdapter: PaymentsAdapter

    private var selectedMonth: YearMonth = YearMonth.now()

    private fun currentMonth(): YearMonth = YearMonth.now()

    private fun formatRuMonth(month: YearMonth): String {
        val ru = mapOf(
            1 to "Январь", 2 to "Февраль", 3 to "Март", 4 to "Апрель",
            5 to "Май", 6 to "Июнь", 7 to "Июль", 8 to "Август",
            9 to "Сентябрь", 10 to "Октябрь", 11 to "Ноябрь", 12 to "Декабрь"
        )
        return "${ru[month.monthValue]} ${month.year}"
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPaymentsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecycler()
        setupSwipeRefresh()
        observeViewModel()
        binding.paymentsPeriodTextView.text = formatRuMonth(selectedMonth)
        paymentsViewModel.refreshPayments(selectedMonth.toString())

    }

    // Настройка RecyclerView и адаптера
    private fun setupRecycler() {
        paymentsAdapter = PaymentsAdapter()
        binding.paymentsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = paymentsAdapter
        }
    }

    // Обработчик swipe-to-refresh
    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            paymentsViewModel.refreshPayments(selectedMonth.toString())
        }
    }

    // Подписка на Flow из ViewModel
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                // Поток с платежами
                launch {
                    paymentsViewModel.payments.collect { items ->
                        paymentsAdapter.submitList(items)

                        // empty state
                        binding.emptyTextView.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
                        binding.paymentsRecyclerView.visibility = if (items.isEmpty()) View.GONE else View.VISIBLE
                    }
                }

                // Поток с состоянием UI
                launch {
                    paymentsViewModel.uiState.collect { state ->
                        when (state) {
                            is PaymentsUiState.Idle -> {
                                binding.progressBar.visibility = View.GONE
                                binding.swipeRefresh.isRefreshing = false
                            }
                            is PaymentsUiState.Loading -> {
                                binding.progressBar.visibility = View.VISIBLE
                            }
                            is PaymentsUiState.Success -> {
                                binding.progressBar.visibility = View.GONE
                                binding.swipeRefresh.isRefreshing = false
                            }
                            is PaymentsUiState.Error -> {
                                binding.progressBar.visibility = View.GONE
                                binding.swipeRefresh.isRefreshing = false
                                showMessage(state.message)
                            }
                        }
                    }
                }
            }
        }
    }


    // Показ короткого сообщения пользователю
    private fun showMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
