package com.example.rostelecom.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rostelecom.domain.model.BillingSummary
import com.example.rostelecom.domain.repository.BillingRepository
import com.example.rostelecom.domain.repository.ContractRepository
import com.example.rostelecom.domain.repository.ServiceRepository
import com.example.rostelecom.domain.repository.SessionRepository
import com.example.rostelecom.domain.repository.UserRepository
import com.example.rostelecom.model.ContractEntity
import com.example.rostelecom.model.ServiceEntity
import com.example.rostelecom.model.UserEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val contractRepository: ContractRepository,
    private val serviceRepository: ServiceRepository,
    private val sessionRepository: SessionRepository,
    private val billingRepository: BillingRepository // ✅ NEW
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Idle)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val currentUser: StateFlow<UserEntity?> =
        userRepository.getCurrentUserFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val contracts: StateFlow<List<ContractEntity>> =
        contractRepository.getContractsFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ✅ Billing summary state
    private val _billingSummary = MutableStateFlow<BillingSummary?>(null)
    val billingSummary: StateFlow<BillingSummary?> = _billingSummary.asStateFlow()

    private val selectedLocalContractId = MutableStateFlow<Long?>(null)
    private val selectedContractNumberForApi = MutableStateFlow<String?>(null)

    private val servicesFlow: Flow<List<ServiceEntity>> =
        selectedLocalContractId.flatMapLatest { localId ->
            if (localId == null) flowOf(emptyList())
            else serviceRepository.getServicesByContractIdFlow(localId)
        }

    val services: StateFlow<List<ServiceEntity>> =
        servicesFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun selectContract(localContractId: Long, contractNumberForApi: String) {
        selectedLocalContractId.value = localContractId
        selectedContractNumberForApi.value = contractNumberForApi
    }

    /**
     * Вызываем при первом заходе на экран — чтобы не было пусто без свайпа.
     */
    fun onEnterScreen() {
        refreshContractsIfNeeded()
        refreshBillingSummary()
    }

    fun refreshContractsIfNeeded() {
        if (contracts.value.isNotEmpty()) return
        refreshContracts()
    }

    fun refreshAll() {
        refreshContracts()
        refreshBillingSummary()
    }

    fun refreshContracts() {
        val token = sessionRepository.getToken().orEmpty()
        val userId = sessionRepository.getUserId()

        if (token.isBlank()) {
            _uiState.value = HomeUiState.Error("Not authorized")
            return
        }
        if (userId == null) {
            _uiState.value = HomeUiState.Error("User id not set")
            return
        }

        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            runCatching {
                contractRepository.refreshContracts(token = token, userId = userId)
            }.onSuccess {
                _uiState.value = HomeUiState.Success("Данные обновлены")
            }.onFailure { e ->
                _uiState.value = HomeUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun refreshBillingSummary() {
        val token = sessionRepository.getToken().orEmpty()
        if (token.isBlank()) {
            _uiState.value = HomeUiState.Error("Not authorized")
            return
        }

        viewModelScope.launch {
            // Не обязательно ставить Loading, чтобы не мигал прогресс на весь экран.
            // Оставим текущий подход: если хочешь — можно показывать ProgressBar.
            runCatching {
                billingRepository.getSummary(token)
            }.onSuccess { summary ->
                _billingSummary.value = summary
            }.onFailure { e ->
                // не критично для Главной — покажем ошибку (как у тебя принято)
                _uiState.value = HomeUiState.Error(e.message ?: "Billing error")
            }
        }
    }

    fun refreshServices() {
        val token = sessionRepository.getToken().orEmpty()
        val localId = selectedLocalContractId.value
        val contractNumberForApi = selectedContractNumberForApi.value

        if (token.isBlank()) {
            _uiState.value = HomeUiState.Error("Not authorized")
            return
        }
        if (localId == null || contractNumberForApi.isNullOrBlank()) {
            _uiState.value = HomeUiState.Error("Select contract first")
            return
        }

        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            runCatching {
                serviceRepository.refreshServices(
                    token = token,
                    localContractId = localId,
                    contractNumberForApi = contractNumberForApi
                )
            }.onSuccess {
                _uiState.value = HomeUiState.Success("Услуги обновлены")
            }.onFailure { e ->
                _uiState.value = HomeUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}

sealed class HomeUiState {
    object Idle : HomeUiState()
    object Loading : HomeUiState()
    data class Success(val message: String) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}
