package com.example.rostelecom.domain.repository

import com.example.rostelecom.model.UsageEntity
import kotlinx.coroutines.flow.Flow

interface UsageRepository {
    fun getUsageFlow(): Flow<List<UsageEntity>>
    fun getUsageByContractIdFlow(contractId: Long): Flow<List<UsageEntity>>
    fun getUsageByContractIdAndPeriodFlow(contractId: Long, periodDate: Long): Flow<List<UsageEntity>>
    suspend fun refreshUsage(token: String, contractId: String, month: String)
    suspend fun clearUsageCache()
}
