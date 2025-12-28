package com.example.rostelecom.ui.payments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rostelecom.domain.repository.PaymentRepository
import com.example.rostelecom.domain.repository.SessionRepository
import com.example.rostelecom.model.PaymentEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class PaymentsViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository,
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PaymentsUiState>(PaymentsUiState.Idle)
    val uiState: StateFlow<PaymentsUiState> = _uiState.asStateFlow()

    // 1) Делаем Flow, который в любой момент может "пересчитаться"
    // (в будущем мы улучшим это на DataStore/Flow из Preference)
    private val userIdFlow = MutableStateFlow<Long?>(sessionRepository.getUserId())

    // 2) Список платежей зависит от userId
    val payments: StateFlow<List<PaymentEntity>> =
        userIdFlow.flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else paymentRepository.getPaymentsByUserIdFlow(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Если хочешь, можешь дергать это из Fragment.onResume() (не обязательно)
    fun reloadUserIdFromSession() {
        userIdFlow.value = sessionRepository.getUserId()
    }

    fun refreshPayments(month: String) {
        val token = sessionRepository.getToken().orEmpty()
        val id = sessionRepository.getUserId()

        if (token.isBlank()) {
            _uiState.value = PaymentsUiState.Error("Not authorized")
            return
        }
        if (id == null) {
            _uiState.value = PaymentsUiState.Error("User id not set")
            return
        }

        viewModelScope.launch {
            _uiState.value = PaymentsUiState.Loading
            runCatching {
                paymentRepository.refreshPayments(token = token, month = month, userId = id)
            }.onSuccess {
                _uiState.value = PaymentsUiState.Success("Payments updated")
                // чтобы на всякий случай обновить подписку, если id появился только что
                userIdFlow.value = id
            }.onFailure { e ->
                _uiState.value = PaymentsUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}

sealed class PaymentsUiState {
    object Idle : PaymentsUiState()
    object Loading : PaymentsUiState()
    data class Success(val message: String) : PaymentsUiState()
    data class Error(val message: String) : PaymentsUiState()
}
