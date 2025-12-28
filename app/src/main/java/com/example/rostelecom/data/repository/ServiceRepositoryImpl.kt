package com.example.rostelecom.data.repository

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import com.example.rostelecom.data.dao.ServiceDao
import com.example.rostelecom.model.ServiceEntity
import com.example.rostelecom.network.RostelecomApi
import com.example.rostelecom.network.Service
import com.example.rostelecom.domain.repository.ServiceRepository
import com.example.rostelecom.data.preference.PreferenceManager

class ServiceRepositoryImpl @Inject constructor(
    private val api: RostelecomApi,
    private val dao: ServiceDao,
    private val preferenceManager: PreferenceManager
) : ServiceRepository {

    // ----------------------------
    // 1) FLOW методы (данные из БД)
    // ----------------------------

    /** Все услуги из БД (реактивно). */
    fun getServicesFlow(): Flow<List<ServiceEntity>> {
        return dao.observeAll()
    }

    /** Все услуги по конкретному договору (локальный contractId из Room). */
    override fun getServicesByContractIdFlow(contractId: Long): Flow<List<ServiceEntity>> {
        return dao.observeByContractId(contractId)
    }

    /** Услуги по договору с фильтром по статусу (например, ACTIVE/SUSPENDED). */
    fun getServicesByContractIdAndStatusFlow(
        contractId: Long,
        status: String
    ): Flow<List<ServiceEntity>> {
        return dao.observeByContractIdAndStatus(contractId, status)
    }

    // ----------------------------
    // 2) REFRESH методы (сервер -> БД)
    // ----------------------------

    /**
     * Базовый refresh по шаблону.
     *
     * ВАЖНО: API получения услуг требует contractId в path,
     * поэтому корректный refresh — это refreshServices(token, contractId).
     */
    fun refreshServices(token: String, contractId: String) {
        try {
            throw IllegalArgumentException(
                "Для обновления услуг нужен contractId. Используйте refreshServices(token, contractId)."
            )
        } catch (e: Exception) {
            throw e
        }
    }

    /**
     * Загружает услуги по договору с сервера и сохраняет их в БД.
     * contractId — id договора в формате API (String).
     */
    override suspend fun refreshServices(
        token: String,
        localContractId: Long,
        contractNumberForApi: String
    ) {
        try {
            val response = api.getContractServices(
                authorization = "Bearer $token",
                contractId = contractNumberForApi
            )

            // Лучше удалить услуги только этого договора (если добавите метод в DAO),
            // а пока — как минимум не подставлять "contractId.toLongOrNull()".
            dao.deleteAll()

            val entities = response.services.map { service ->
                service.toEntity(localContractId)
            }

            dao.insertAll(entities)
        } catch (e: Exception) {
            throw e
        }
    }


    // ----------------------------
    // 3) Дополнительные методы
    // ----------------------------

    /** Очистка локального кеша услуг (например, при logout). */
    override suspend fun clearServicesCache() {
        try {
            dao.deleteAll()
        } catch (e: Exception) {
            throw e
        }
    }

    // ----------------------------
    // Mappers
    // ----------------------------

    /**
     * Маппинг сетевой модели Service -> Room ServiceEntity.
     *
     * ВАЖНО:
     * - В API Service.id — String, а в Room PK autoGenerate Long, поэтому ставим id = 0L. [file:12][file:14]
     * - Поля маппятся по смыслу: name -> service_name, isActive -> status и т.д. [file:12][file:14]
     */
    private fun Service.toEntity(localContractId: Long): ServiceEntity {
        val now = System.currentTimeMillis()

        val status = when (this.isActive) {
            true -> "ACTIVE"
            false -> "SUSPENDED"
            null -> "UNKNOWN"
        }

        return ServiceEntity(
            id = 0L,
            contractId = localContractId,
            serviceName = this.name,
            serviceType = this.name, // при необходимости замените на более корректную логику
            status = status,
            monthlyFee = this.monthlyFee ?: 0.0,
            updatedAt = now
        )
    }

}
