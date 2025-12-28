package com.example.rostelecom.domain.usecase

import com.example.rostelecom.domain.repository.UsageRepository
import javax.inject.Inject

class RefreshUsageUseCase @Inject constructor(
    private val usageRepository: UsageRepository
) {
    suspend operator fun invoke(token: String, contractId: String, month: String) {
        usageRepository.refreshUsage(token, contractId, month)
    }
}
