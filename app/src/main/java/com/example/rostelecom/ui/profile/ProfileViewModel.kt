package com.example.rostelecom.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rostelecom.domain.repository.ContractRepository
import com.example.rostelecom.domain.repository.SessionRepository
import com.example.rostelecom.domain.usecase.LogoutUseCase
import com.example.rostelecom.domain.usecase.RefreshProfileUseCase
import com.example.rostelecom.domain.usecase.ObserveCurrentUserUseCase
import com.example.rostelecom.model.ContractEntity
import com.example.rostelecom.model.UserEntity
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
class ProfileViewModel @Inject constructor(
    private val refreshProfileUseCase: RefreshProfileUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val observeCurrentUserUseCase: ObserveCurrentUserUseCase,
    private val contractRepository: ContractRepository,
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Idle)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    val currentUser: StateFlow<UserEntity?> =
        observeCurrentUserUseCase()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val userIdFlow = MutableStateFlow<Long?>(sessionRepository.getUserId())

    val contracts: StateFlow<List<ContractEntity>> =
        userIdFlow.flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else contractRepository.getContractsByUserIdFlow(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ✅ ВОТ СЮДА (внутрь класса) добавляем “однократный” автозапуск
    private var hasLoadedOnce = false

    fun refreshProfileIfNeeded() {
        if (hasLoadedOnce) return
        hasLoadedOnce = true
        refreshProfile()
    }

    fun refreshProfile() {
        val token = sessionRepository.getToken().orEmpty()
        if (token.isBlank()) {
            _uiState.value = ProfileUiState.Error("Not authorized")
            return
        }

        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading
            runCatching { refreshProfileUseCase(token) }
                .onSuccess {
                    _uiState.value = ProfileUiState.Success("Profile updated")
                    userIdFlow.value = sessionRepository.getUserId()
                    val uid = sessionRepository.getUserId()
                    userIdFlow.value = uid

                    if (uid != null) {
                        runCatching { contractRepository.refreshContracts(token, uid) }
                    }
                }
                .onFailure { e ->
                    _uiState.value = ProfileUiState.Error(e.message ?: "Unknown error")
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading
            runCatching { logoutUseCase() }
                .onSuccess {
                    userIdFlow.value = null
                    hasLoadedOnce = false
                    _uiState.value = ProfileUiState.Success("Logged out")
                }
                .onFailure { e ->
                    _uiState.value = ProfileUiState.Error(e.message ?: "Unknown error")
                }
        }
    }
}

sealed class ProfileUiState {
    object Idle : ProfileUiState()
    object Loading : ProfileUiState()
    data class Success(val message: String) : ProfileUiState()
    data class Error(val message: String) : ProfileUiState()
}
