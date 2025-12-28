package com.example.rostelecom.domain.repository

import com.example.rostelecom.model.ServiceEntity
import kotlinx.coroutines.flow.Flow

interface ServiceRepository {
    fun getServicesByContractIdFlow(contractId: Long): Flow<List<ServiceEntity>>
    suspend fun refreshServices(
        token: String,
        localContractId: Long,
        contractNumberForApi: String
    )
    suspend fun clearServicesCache()
}
