package com.example.rostelecom.ui.usage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rostelecom.domain.repository.ContractRepository
import com.example.rostelecom.domain.repository.SessionRepository
import com.example.rostelecom.domain.repository.UsageRepository
import com.example.rostelecom.model.UsageEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@HiltViewModel
class UsageViewModel @Inject constructor(
    private val usageRepository: UsageRepository,
    private val contractRepository: ContractRepository,
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UsageUiState>(UsageUiState.Idle)
    val uiState: StateFlow<UsageUiState> = _uiState.asStateFlow()

    private val localContractId = MutableStateFlow<Long?>(null)
    private val contractIdForApi = MutableStateFlow<String?>(null)

    private val selectedMonth = MutableStateFlow<String?>(null) // "YYYY-MM"
    val selectedMonthState: StateFlow<String?> = selectedMonth.asStateFlow()

    private val usageFlow: Flow<List<UsageEntity>> =
        combine(localContractId, selectedMonth) { id, month -> id to month }
            .flatMapLatest { (id, month) ->
                if (id == null) return@flatMapLatest flowOf(emptyList())
                if (month.isNullOrBlank()) {
                    usageRepository.getUsageByContractIdFlow(id)
                } else {
                    val periodDate = monthToPeriodDateMillis(month)
                    usageRepository.getUsageByContractIdAndPeriodFlow(id, periodDate)
                }
            }

    val usage: StateFlow<List<UsageEntity>> =
        usageFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        // 1) Месяц по умолчанию = текущий
        if (selectedMonth.value.isNullOrBlank()) {
            selectedMonth.value = currentMonthYm()
        }

        // 2) Контракт по умолчанию = первый из Room
        viewModelScope.launch {
            contractRepository.getContractsFlow()
                .collect { contracts ->
                    if (localContractId.value == null && contracts.isNotEmpty()) {
                        val first = contracts.first()
                        // В демо используем localId как apiId (строка)
                        setContract(first.id, first.id.toString())
                        refreshUsage()
                    }
                }
        }
    }

    fun setContract(localId: Long, apiContractId: String) {
        localContractId.value = localId
        contractIdForApi.value = apiContractId
    }

    fun setMonth(month: String?) {
        selectedMonth.value = month
    }

    fun refreshUsage() {
        val token = sessionRepository.getToken().orEmpty()
        val apiId = contractIdForApi.value

        // ✅ month по умолчанию = текущий
        val month = (selectedMonth.value?.takeIf { it.isNotBlank() } ?: currentMonthYm())
            .also { selectedMonth.value = it } // чтобы UI сразу показывал выбранный месяц

        if (token.isBlank()) {
            _uiState.value = UsageUiState.Error("Not authorized")
            return
        }
        if (apiId.isNullOrBlank()) {
            _uiState.value = UsageUiState.Error("Contract not set")
            return
        }

        viewModelScope.launch {
            _uiState.value = UsageUiState.Loading
            runCatching {
                usageRepository.refreshUsage(token = token, contractId = apiId, month = month)
            }.onSuccess {
                _uiState.value = UsageUiState.Success("Usage updated")
            }.onFailure { e ->
                _uiState.value = UsageUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    private fun currentMonthYm(): String {
        val now = LocalDate.now()
        val m = now.monthValue
        return "${now.year}-${if (m < 10) "0$m" else m}"
    }

    private fun monthToPeriodDateMillis(month: String): Long {
        val parts = month.split("-")
        require(parts.size == 2) { "month must be YYYY-MM" }
        val year = parts[0].toInt()
        val monthNumber = parts[1].toInt()
        val localDate = LocalDate.of(year, monthNumber, 1)
        return localDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
}

sealed class UsageUiState {
    object Idle : UsageUiState()
    object Loading : UsageUiState()
    data class Success(val message: String) : UsageUiState()
    data class Error(val message: String) : UsageUiState()
}
