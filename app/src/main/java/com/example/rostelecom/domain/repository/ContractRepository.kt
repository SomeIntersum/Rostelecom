package com.example.rostelecom.domain.repository

import com.example.rostelecom.model.ContractEntity
import kotlinx.coroutines.flow.Flow

interface ContractRepository {
    fun getContractsFlow(): Flow<List<ContractEntity>>
    fun getContractsByUserIdFlow(userId: Long): Flow<List<ContractEntity>>
    suspend fun refreshContracts(token: String, userId: Long)
    suspend fun clearContractsCache()
}
