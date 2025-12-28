package com.example.rostelecom.ui.profile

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
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.rostelecom.R
import com.example.rostelecom.databinding.FragmentProfileBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val profileViewModel: ProfileViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.logoutButton.setOnClickListener {
            profileViewModel.logout()
        }

        observeViewModel()

        // Авто-обновление при входе на экран (один раз)
        profileViewModel.refreshProfileIfNeeded()
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                // Пользователь
                launch {
                    profileViewModel.currentUser.collect { user ->
                        if (user != null) {
                            binding.fullNameTextView.text =
                                user.fullName.ifBlank { "Пользователь" }

                            binding.phoneTextView.text = user.phone.orEmpty()
                            binding.phoneTextView.isVisible = user.phone.isNotBlank()

                            binding.emailTextView.text = user.email.orEmpty()
                            binding.emailTextView.isVisible = user.email.isNotBlank()
                        } else {
                            binding.fullNameTextView.text = "Пользователь"
                            binding.phoneTextView.isVisible = false
                            binding.emailTextView.isVisible = false
                        }
                    }
                }

                // Договоры (краткая статистика)
                launch {
                    profileViewModel.contracts.collect { contracts ->
                        val active = contracts.count { it.status.equals("active", true) }
                        binding.contractsSummaryTextView.text =
                            "Всего: ${contracts.size} • Активных: $active"
                    }
                }

                // UI state
                launch {
                    profileViewModel.uiState.collect { state ->
                        when (state) {
                            is ProfileUiState.Idle -> {
                                binding.progressBar.isVisible = false
                            }

                            is ProfileUiState.Loading -> {
                                binding.progressBar.isVisible = true
                            }

                            is ProfileUiState.Success -> {
                                binding.progressBar.isVisible = false

                                if (state.message == "Logged out") {
                                    navigateToLoginClearingBackstack()
                                } else {
                                    // Можно показывать тост только если хочешь.
                                    // Для авто-refresh на входе иногда лучше не спамить.
                                    // showMessage(state.message)
                                }
                            }

                            is ProfileUiState.Error -> {
                                binding.progressBar.isVisible = false
                                showMessage(state.message)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun navigateToLoginClearingBackstack() {
        val options = NavOptions.Builder()
            .setPopUpTo(R.id.nav_graph, true)
            .build()

        findNavController().navigate(R.id.loginFragment, null, options)
    }

    private fun showMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
