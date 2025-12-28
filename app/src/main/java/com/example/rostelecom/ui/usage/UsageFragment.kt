package com.example.rostelecom.ui.usage

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rostelecom.databinding.FragmentUsageBinding
import com.example.rostelecom.ui.common.formatYmToRuMonthTitle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.time.LocalDate

@AndroidEntryPoint
class UsageFragment : Fragment() {

    private var _binding: FragmentUsageBinding? = null
    private val binding get() = _binding!!

    private val usageViewModel: UsageViewModel by viewModels()
    private lateinit var usageAdapter: UsageAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUsageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecycler()
        setupSwipeRefresh()
        setupMonthPicker()
        observeViewModel()
        // при первом заходе ставим текущий месяц и грузим данные
        val initialYm = currentYm()
        usageViewModel.setMonth(initialYm)
        usageViewModel.refreshUsage()

    }

    private fun setupRecycler() {
        usageAdapter = UsageAdapter()
        binding.usageRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = usageAdapter
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            usageViewModel.refreshUsage()
        }
    }

    private fun setupMonthPicker() {
        binding.usagePeriodCard.setOnClickListener {
            val months = lastMonths(6) // список "YYYY-MM"
            val titles = months.map { formatYmToRuMonthTitle(it) }.toTypedArray()

            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Выберите месяц")
                .setItems(titles) { _, which ->
                    val ym = months[which]
                    usageViewModel.setMonth(ym)
                    usageViewModel.refreshUsage()
                }
                .setNegativeButton("Отмена", null)
                .show()
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch {
                    usageViewModel.selectedMonthState.collect { ym ->
                        binding.usagePeriodTextView.text =
                            if (ym.isNullOrBlank()) "Выбрать месяц" else formatYmToRuMonthTitle(ym)
                    }
                }

                launch {
                    usageViewModel.usage.collect { list ->
                        usageAdapter.submitList(list)

                        val empty = list.isEmpty()
                        binding.emptyTextView.isVisible = empty
                        binding.usageRecyclerView.isVisible = !empty
                    }
                }

                launch {
                    usageViewModel.uiState.collect { state ->
                        when (state) {
                            is UsageUiState.Idle -> {
                                binding.progressBar.isVisible = false
                                binding.swipeRefresh.isRefreshing = false
                            }
                            is UsageUiState.Loading -> {
                                binding.progressBar.isVisible = true
                            }
                            is UsageUiState.Success -> {
                                binding.progressBar.isVisible = false
                                binding.swipeRefresh.isRefreshing = false
                            }
                            is UsageUiState.Error -> {
                                binding.progressBar.isVisible = false
                                binding.swipeRefresh.isRefreshing = false
                                showMessage(state.message)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun lastMonths(count: Int): List<String> {
        val now = LocalDate.now()
        return (0 until count).map { i ->
            val d = now.minusMonths(i.toLong())
            val m = d.monthValue
            "${d.year}-${if (m < 10) "0$m" else m}"
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun currentYm(): String {
        val now = LocalDate.now()
        val m = now.monthValue
        return "${now.year}-${if (m < 10) "0$m" else m}"
    }
}
