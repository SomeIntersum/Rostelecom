package com.example.rostelecom.data.repository

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import com.example.rostelecom.data.dao.ContractDao
import com.example.rostelecom.model.ContractEntity
import com.example.rostelecom.network.Contract
import com.example.rostelecom.network.RostelecomApi
import com.example.rostelecom.domain.repository.ContractRepository
import com.example.rostelecom.data.preference.PreferenceManager

class ContractRepositoryImpl @Inject constructor(
    private val api: RostelecomApi,
    private val dao: ContractDao,
    private val preferenceManager: PreferenceManager
) : ContractRepository {

    // ----------------------------
    // 1) FLOW методы (данные из БД)
    // ----------------------------

    /** Все договоры из БД (реактивно). */
    override fun getContractsFlow(): Flow<List<ContractEntity>> {
        return dao.observeAll()
    }

    /** Все договоры конкретного пользователя (локальный userId из Room). */
    override fun getContractsByUserIdFlow(userId: Long): Flow<List<ContractEntity>> {
        return dao.observeByUserId(userId)
    }

    /** Договор по номеру (если номер уникален в бизнес-логике). */
    fun getContractByNumberFlow(contractNumber: String): Flow<ContractEntity?> {
        return dao.observeByContractNumber(contractNumber)
    }

    // ----------------------------
    // 2) REFRESH методы (сервер -> БД)
    // ----------------------------

    /**
     * Обновляет список договоров с сервера и сохраняет в БД.
     * Ошибки пробрасываются наверх (как требуется).
     *
     * ВАЖНО:
     * - В API Contract.id — String (серверный), а в Room ContractEntity.id — autoGenerate Long (локальный). [file:20][file:21]
     * - Поэтому не пытаемся "склеивать" PK по serverId, а вставляем как новые записи (id=0L).
     *   Для предотвращения дублей лучше чистить таблицу или делать merge по contractNumber. [file:21][file:19]
     */
    override suspend fun refreshContracts(token: String, userId: Long) {
        try {
            val response = api.getContracts(authorization = "Bearer $token")

            // Простой и предсказуемый вариант: очистили и записали заново.
            // Если нужно хранить договоры нескольких пользователей — лучше удалять по userId (добавить метод в DAO).
            dao.deleteAll()

            val entities = response.contracts.map { it.toEntity(userId) }
            dao.insertAll(entities)
        } catch (e: Exception) {
            throw e
        }
    }

    /**
     * Версия refresh по шаблону (без userId) — оставляем для единообразия,
     * но бросаем понятную ошибку, потому что ContractEntity требует userId (FK). [file:21]
     */
    fun refreshContracts(token: String) {
        try {
            throw IllegalArgumentException(
                "Для сохранения договоров нужен локальный userId (FK -> USERS.id). " +
                        "Используйте refreshContracts(token, userId)."
            )
        } catch (e: Exception) {
            throw e
        }
    }

    // ----------------------------
    // 3) Дополнительные методы
    // ----------------------------

    /** Очистка локального кэша договоров (например, при logout). */
    override suspend fun clearContractsCache() {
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
     * Маппинг сетевой модели Contract -> Room ContractEntity.
     *
     * ВАЖНО:
     * - В API нет startDate/updatedAt в предоставленной модели, поэтому ставим now как дефолт. [file:20][file:21]
     * - В contractNumber кладём поле number из API. [file:20][file:21]
     */
    private fun Contract.toEntity(userId: Long): ContractEntity {
        val now = System.currentTimeMillis()

        return ContractEntity(
            id = 0L, // PK autoGenerate
            userId = userId,
            contractNumber = this.number.orEmpty(),
            status = this.status.orEmpty(),
            address = this.address.orEmpty(),
            startDate = now,
            updatedAt = now
        )
    }
}
