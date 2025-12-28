package com.example.rostelecom.ui.support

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
import com.example.rostelecom.databinding.FragmentSupportBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SupportFragment : Fragment() {

    private var _binding: FragmentSupportBinding? = null
    private val binding get() = _binding!!

    private val supportViewModel: SupportViewModel by viewModels()
    private lateinit var ticketsAdapter: TicketsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSupportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecycler()
        setupSwipeRefresh()
        setupCreateTicket()
        observeViewModel()

        // На входе — обновим список тикетов, чтобы экран не был пустым
        supportViewModel.refreshTickets()
    }

    private fun setupRecycler() {
        ticketsAdapter = TicketsAdapter()
        binding.ticketsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = ticketsAdapter
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            supportViewModel.refreshTickets()
        }
    }

    private fun setupCreateTicket() {
        binding.createTicketButton.setOnClickListener {
            val subject = binding.subjectEditText.text?.toString()?.trim().orEmpty()
            val description = binding.descriptionEditText.text?.toString()?.trim().orEmpty()

            // сброс ошибок
            binding.subjectInputLayout.error = null
            binding.descriptionInputLayout.error = null

            var hasError = false
            if (subject.isBlank()) {
                binding.subjectInputLayout.error = "Введите тему"
                hasError = true
            }
            if (description.isBlank()) {
                binding.descriptionInputLayout.error = "Введите описание"
                hasError = true
            }
            if (hasError) return@setOnClickListener

            supportViewModel.createTicket(subject, description)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch {
                    supportViewModel.tickets.collect { list ->
                        ticketsAdapter.submitList(list)

                        // empty state
                        val empty = list.isEmpty()
                        binding.emptyTextView.isVisible = empty
                        binding.ticketsRecyclerView.isVisible = !empty
                    }
                }

                launch {
                    supportViewModel.uiState.collect { state ->
                        when (state) {
                            is SupportUiState.Idle -> {
                                binding.progressBar.isVisible = false
                                binding.swipeRefresh.isRefreshing = false
                                binding.createTicketButton.isEnabled = true
                            }
                            is SupportUiState.Loading -> {
                                binding.progressBar.isVisible = true
                                binding.createTicketButton.isEnabled = false
                            }
                            is SupportUiState.Success -> {
                                binding.progressBar.isVisible = false
                                binding.swipeRefresh.isRefreshing = false
                                binding.createTicketButton.isEnabled = true
                                hideKeyboard()

                                showMessage(state.message)

                                // обновляем список ТОЛЬКО после создания тикета
                                if (state.message == "Обращение отправлено") {
                                    binding.subjectEditText.text?.clear()
                                    binding.descriptionEditText.text?.clear()
                                    supportViewModel.refreshTickets()
                                }
                            }
                            is SupportUiState.Error -> {
                                binding.progressBar.isVisible = false
                                binding.swipeRefresh.isRefreshing = false
                                binding.createTicketButton.isEnabled = true
                                showMessage(state.message)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun hideKeyboard() {
        val imm = requireContext()
            .getSystemService(android.content.Context.INPUT_METHOD_SERVICE)
                as android.view.inputmethod.InputMethodManager
        imm.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    private fun showMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
