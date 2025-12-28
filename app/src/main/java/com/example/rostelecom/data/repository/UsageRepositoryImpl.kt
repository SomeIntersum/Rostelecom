package com.example.rostelecom.data.repository

import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import com.example.rostelecom.data.dao.UsageDao
import com.example.rostelecom.model.UsageEntity
import com.example.rostelecom.network.RostelecomApi
import com.example.rostelecom.network.Usage
import com.example.rostelecom.domain.repository.UsageRepository
import com.example.rostelecom.data.preference.PreferenceManager
import android.util.Log
class UsageRepositoryImpl @Inject constructor(
    private val api: RostelecomApi,
    private val dao: UsageDao,
    private val preferenceManager: PreferenceManager
) : UsageRepository {

    // ----------------------------
    // 1) FLOW методы (данные из БД)
    // ----------------------------

    /** Вся история usage из БД (реактивно). */
    override fun getUsageFlow(): Flow<List<UsageEntity>> {
        return dao.observeAll()
    }

    /** История usage по конкретному договору (локальный contractId из Room). */
    override fun getUsageByContractIdFlow(contractId: Long): Flow<List<UsageEntity>> {
        return dao.observeByContractId(contractId)
    }

    /** Usage по договору за конкретный период (period_date хранится как epoch millis). */
    override fun getUsageByContractIdAndPeriodFlow(
        contractId: Long,
        periodDate: Long
    ): Flow<List<UsageEntity>> {
        return dao.observeByContractIdAndPeriod(contractId, periodDate)
    }

    // ----------------------------
    // 2) REFRESH методы (сервер -> БД)
    // ----------------------------

    /**
     * Базовый refresh по шаблону.
     *
     * ВАЖНО: API /usage требует contractId и month (YYYY-MM),
     * поэтому здесь выбрасываем понятную ошибку и предлагаем использовать перегрузку ниже.
     */
    fun refreshUsage(token: String) {
        try {
            throw IllegalArgumentException(
                "Для refreshUsage нужны contractId и month (YYYY-MM). " +
                        "Используйте refreshUsage(token, contractId, month)."
            )
        } catch (e: Exception) {
            throw e
        }
    }

    /**
     * Реальный refresh usage:
     * - Загружает usage с сервера
     * - Сохраняет в БД через DAO
     * - Ошибки пробрасывает наверх
     *
     * contractId — id договора в формате API (String), month — \"YYYY-MM\".
     */
    override suspend fun refreshUsage(
        token: String,
        contractId: String,
        month: String
    ) {
        val contractsResponse = api.getContracts(authorization = "Bearer $token")
        val serverContractId = contractsResponse.contracts.firstOrNull()?.id
            ?: throw IllegalStateException("No contracts on server")
        try {
            Log.d("UsageRepository", "refreshUsage contractId=$serverContractId month=$month token=${token.take(10)}...")
            val response = api.getUsage(
                authorization = "Bearer $token",
                contractId = serverContractId,
                month = month
            )

            val contractIdLong = contractId.toLongOrNull() ?: 0L
            val periodDate = monthToPeriodDateMillis(month)

            dao.deleteAll()

            val entities = response.usage.map { it.toEntity(contractIdLong, periodDate) }
            dao.insertAll(entities)
        } catch (e: Exception) {
            Log.d("UsageRepository", "refreshUsage serverContractId=$serverContractId month=$month")
            throw e
        }
    }

    // ----------------------------
    // 3) Дополнительные методы
    // ----------------------------

    /** Очистка локального кэша usage (например, при logout). */
    override suspend fun clearUsageCache() {
        try {
            dao.deleteAll()
        } catch (e: Exception) {
            throw e
        }
    }

    // ----------------------------
    // Mappers / helpers
    // ----------------------------

    /**
     * Преобразование month \"YYYY-MM\" -> epoch millis (первый день месяца, начало суток).
     * Это совпадает с вашим описанием period_date: \"например, первый день месяца\". [file:8]
     */
    private fun monthToPeriodDateMillis(month: String): Long {
        val parts = month.split("-")
        require(parts.size == 2) { "Неверный формат month: $month, ожидается YYYY-MM" }

        val year = parts[0].toInt()
        val monthNumber = parts[1].toInt()

        val localDate = LocalDate.of(year, monthNumber, 1)
        return localDate
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    /** Маппинг сетевой модели Usage в Room UsageEntity. */
    private fun Usage.toEntity(
        contractId: Long,
        periodDate: Long
    ): UsageEntity {
        val now = System.currentTimeMillis()

        return UsageEntity(
            id = 0L, // PK autoGenerate
            contractId = contractId,
            serviceType = this.type.orEmpty(),
            usageAmount = this.value ?: 0.0,
            measurementUnit = this.unit.orEmpty(),
            periodDate = periodDate,
            updatedAt = now
        )
    }
}
