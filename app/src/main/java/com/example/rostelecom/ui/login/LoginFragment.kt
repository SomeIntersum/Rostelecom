package com.example.rostelecom.ui.login

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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
import com.example.rostelecom.data.preference.PreferenceManager
import com.example.rostelecom.databinding.FragmentLoginBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding: FragmentLoginBinding get() = _binding!!

    private val viewModel: LoginViewModel by viewModels()

    @Inject lateinit var preferenceManager: PreferenceManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1) Если "не запоминать" — при каждом входе на Login очищаем сессию,
        // чтобы пользователь логинился заново.
        if (!preferenceManager.isRememberMeEnabled()) {
            preferenceManager.clearToken()
            preferenceManager.clearUserId()
        }

        // 2) Если remember_me=true и токен есть — сразу на Home
        val token = preferenceManager.getToken()
        if (preferenceManager.isRememberMeEnabled() && !token.isNullOrBlank()) {
            navigateToHomeClearingBackstack()
            return
        }

        // 3) Чекбокс = сохранённому флагу
        binding.rememberMeCheckbox.isChecked = preferenceManager.isRememberMeEnabled()

        // 4) UX: disable кнопки пока пусто + сброс ошибок по мере ввода
        setupValidation()

        // 5) Кнопка входа
        binding.loginButton.setOnClickListener {
            val phone = binding.phoneInput.text?.toString()?.trim().orEmpty()
            val password = binding.passwordInput.text?.toString()?.trim().orEmpty()

            // сброс ошибок
            binding.phoneTextInputLayout.error = null
            binding.passwordTextInputLayout.error = null

            var hasError = false
            if (phone.isBlank()) {
                binding.phoneTextInputLayout.error = "Введите номер телефона"
                hasError = true
            }
            if (password.isBlank()) {
                binding.passwordTextInputLayout.error = "Введите пароль"
                hasError = true
            }
            if (hasError) return@setOnClickListener

            // запоминаем настройку "remember me"
            preferenceManager.setRememberMe(binding.rememberMeCheckbox.isChecked)

            viewModel.login(phone, password)
        }

        collectState()
    }

    private fun setupValidation() {
        fun updateButtonState() {
            val phoneOk = !binding.phoneInput.text.isNullOrBlank()
            val passOk = !binding.passwordInput.text.isNullOrBlank()
            binding.loginButton.isEnabled = phoneOk && passOk
        }

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // убираем ошибки когда пользователь начинает ввод
                binding.phoneTextInputLayout.error = null
                binding.passwordTextInputLayout.error = null
                updateButtonState()
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        binding.phoneInput.addTextChangedListener(watcher)
        binding.passwordInput.addTextChangedListener(watcher)

        updateButtonState()
    }

    private fun collectState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is LoginUiState.Idle -> {
                            binding.progressBar.isVisible = false
                            // кнопку вернём в правильное состояние
                            binding.loginButton.isEnabled =
                                !binding.phoneInput.text.isNullOrBlank() &&
                                        !binding.passwordInput.text.isNullOrBlank()
                        }

                        is LoginUiState.Loading -> {
                            binding.progressBar.isVisible = true
                            binding.loginButton.isEnabled = false
                        }

                        is LoginUiState.Success -> {
                            binding.progressBar.isVisible = false
                            binding.loginButton.isEnabled = true
                            navigateToHomeClearingBackstack()
                        }

                        is LoginUiState.Error -> {
                            binding.progressBar.isVisible = false
                            binding.loginButton.isEnabled = true

                            // показываем ошибку как toast (и можно ещё подсветить поле)
                            Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    private fun navigateToHomeClearingBackstack() {
        val options = NavOptions.Builder()
            .setPopUpTo(R.id.nav_graph, true)
            .build()

        findNavController().navigate(R.id.homeFragment, null, options)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
