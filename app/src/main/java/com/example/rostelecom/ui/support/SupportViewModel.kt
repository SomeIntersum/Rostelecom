package com.example.rostelecom.ui.support

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rostelecom.domain.repository.SessionRepository
import com.example.rostelecom.domain.repository.TicketRepository
import com.example.rostelecom.model.TicketEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SupportViewModel @Inject constructor(
    private val ticketRepository: TicketRepository,
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<SupportUiState>(SupportUiState.Idle)
    val uiState: StateFlow<SupportUiState> = _uiState.asStateFlow()

    private val userIdFlow = MutableStateFlow<Long?>(sessionRepository.getUserId())

    val tickets: StateFlow<List<TicketEntity>> =
        userIdFlow.flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList())
            else ticketRepository.getTicketsByUserIdFlow(uid)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun refreshTickets() {
        val token = sessionRepository.getToken().orEmpty()
        val uid = sessionRepository.getUserId()

        if (token.isBlank()) {
            _uiState.value = SupportUiState.Error("Not authorized")
            return
        }
        if (uid == null) {
            _uiState.value = SupportUiState.Error("User not set. Please re-login.")
            return
        }

        viewModelScope.launch {
            _uiState.value = SupportUiState.Loading
            runCatching {
                // важно: сначала убедимся, что flow подписан на актуальный uid
                userIdFlow.value = uid
                ticketRepository.refreshTickets(token)
            }.onSuccess {
                _uiState.value = SupportUiState.Success("Тикеты обновлены")
            }.onFailure { e ->
                _uiState.value = SupportUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun createTicket(subject: String, description: String) {
        val token = sessionRepository.getToken().orEmpty()
        val uid = sessionRepository.getUserId()

        if (token.isBlank()) {
            _uiState.value = SupportUiState.Error("Not authorized")
            return
        }
        if (uid == null) {
            _uiState.value = SupportUiState.Error("User not set. Please re-login.")
            return
        }

        viewModelScope.launch {
            _uiState.value = SupportUiState.Loading
            runCatching {
                userIdFlow.value = uid
                ticketRepository.createTicket(token, uid, subject, description)
            }.onSuccess {
                _uiState.value = SupportUiState.Success("Обращение отправлено")
            }.onFailure { e ->
                _uiState.value = SupportUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}

sealed class SupportUiState {
    object Idle : SupportUiState()
    object Loading : SupportUiState()
    data class Success(val message: String) : SupportUiState()
    data class Error(val message: String) : SupportUiState()
}
