package com.example.rostelecom.domain.usecase

import com.example.rostelecom.domain.repository.ContractRepository
import com.example.rostelecom.model.ContractEntity
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetContractsFlowUseCase @Inject constructor(
    private val contractRepository: ContractRepository
) {
    operator fun invoke(userId: Long): Flow<List<ContractEntity>> {
        return contractRepository.getContractsByUserIdFlow(userId)
    }
}
