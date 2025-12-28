package com.example.rostelecom.ui.home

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
import com.example.rostelecom.databinding.FragmentHomeBinding
import com.example.rostelecom.ui.common.formatIsoDateToRuDate
import com.example.rostelecom.ui.common.formatRub
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val homeViewModel: HomeViewModel by viewModels()
    private lateinit var contractAdapter: ContractAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSwipeToRefresh()
        observeViewModel()

        // ✅ чтобы Главная не была пустой при первом открытии
        homeViewModel.onEnterScreen()
    }

    private fun setupRecyclerView() {
        contractAdapter = ContractAdapter { contract ->
            homeViewModel.selectContract(
                localContractId = contract.id,
                contractNumberForApi = contract.contractNumber
            )
        }

        binding.contractsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = contractAdapter
        }
    }

    private fun setupSwipeToRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            homeViewModel.refreshAll()
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                // Пользователь (карточка сверху)
                launch {
                    homeViewModel.currentUser.collect { user ->
                        val name = user?.fullName?.takeIf { it.isNotBlank() } ?: "Пользователь"
                        binding.userNameTextView.text = name

                        val phone = user?.phone?.takeIf { it.isNotBlank() }
                        val email = user?.email?.takeIf { it.isNotBlank() }

                        binding.userPhoneTextView.isVisible = phone != null
                        binding.userPhoneTextView.text = phone.orEmpty()

                        binding.userEmailTextView.isVisible = email != null
                        binding.userEmailTextView.text = email.orEmpty()
                    }
                }

                // ✅ Billing summary
                launch {
                    homeViewModel.billingSummary.collect { summary ->
                        if (summary == null) {
                            // пока нет данных — можно показать заглушку
                            binding.balanceTextView.text = "Баланс: —"
                            binding.monthlyFeeTextView.text = "Ежемесячный платёж: —"
                            binding.nextPaymentTextView.text = "Следующее списание: —"
                        } else {
                            binding.balanceTextView.text = "Баланс: ${formatRub(summary.balance)}"
                            binding.monthlyFeeTextView.text = "Ежемесячный платёж: ${formatRub(summary.monthlyFee)}"
                            binding.nextPaymentTextView.text =
                                "Следующее списание: ${formatIsoDateToRuDate(summary.nextPaymentDate)}"
                        }
                    }
                }

                // Контракты
                launch {
                    homeViewModel.contracts.collect { contracts ->
                        contractAdapter.submitList(contracts)

                        val empty = contracts.isEmpty()
                        binding.emptyTextView.isVisible = empty
                        binding.contractsRecyclerView.isVisible = !empty

                        val active = contracts.count { it.status.equals("active", true) }
                        binding.contractsSummaryTextView.text =
                            "Договоров: ${contracts.size} • Активных: $active"
                    }
                }

                // UI state
                launch {
                    homeViewModel.uiState.collect { state ->
                        when (state) {
                            is HomeUiState.Idle -> {
                                binding.progressBar.isVisible = false
                                binding.swipeRefresh.isRefreshing = false
                            }
                            is HomeUiState.Loading -> {
                                binding.progressBar.isVisible = true
                            }
                            is HomeUiState.Success -> {
                                binding.progressBar.isVisible = false
                                binding.swipeRefresh.isRefreshing = false
                            }
                            is HomeUiState.Error -> {
                                binding.progressBar.isVisible = false
                                binding.swipeRefresh.isRefreshing = false
                                showToast(state.message)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
