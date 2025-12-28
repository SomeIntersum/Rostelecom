package com.example.rostelecom.data.repository

import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import com.example.rostelecom.data.dao.TicketDao
import com.example.rostelecom.model.TicketEntity
import com.example.rostelecom.network.CreateTicketRequest
import com.example.rostelecom.network.RostelecomApi
import com.example.rostelecom.network.Ticket
import com.example.rostelecom.domain.repository.TicketRepository
import com.example.rostelecom.data.preference.PreferenceManager

class TicketRepositoryImpl @Inject constructor(
    private val api: RostelecomApi,
    private val dao: TicketDao,
    private val preferenceManager: PreferenceManager
) : TicketRepository {

    // ----------------------------
    // 1) FLOW методы (данные из БД)
    // ----------------------------

    /**
     * Возвращает все тикеты из БД (новые сверху — как в запросе DAO).
     * UI подписывается на Flow и обновляется автоматически.
     */
    fun getTicketsFlow(): Flow<List<TicketEntity>> {
        return dao.observeAll()
    }

    /**
     * Тикеты конкретного пользователя (локальный userId из Room).
     */
    override fun getTicketsByUserIdFlow(userId: Long): Flow<List<TicketEntity>> {
        return dao.observeByUserId(userId)
    }

    /**
     * Тикеты пользователя с фильтром по статусу (например, OPEN/IN_PROGRESS/CLOSED).
     */
    fun getTicketsByUserIdAndStatusFlow(
        userId: Long,
        status: String
    ): Flow<List<TicketEntity>> {
        return dao.observeByUserIdAndStatus(userId, status)
    }

    // ----------------------------
    // 2) REFRESH методы (сервер -> БД)
    // ----------------------------

    /**
     * Обновляет список тикетов с сервера и сохраняет в БД.
     * При ошибке пробрасывает исключение (как требуется).
     */
    override suspend fun refreshTickets(token: String) {
        val userId = preferenceManager.getUserId()
            ?: throw IllegalStateException("User not set (no local userId). Please re-login.")

        val response = api.getTickets(authorization = "Bearer $token")

        // проще: полностью пересохраняем
        dao.deleteAll()

        // ВАЖНО: прокидываем userId, иначе FK падает
        val entities = response.tickets.map { it.toEntity(userIdOverride = userId) }
        dao.insertAll(entities)
    }


    // ----------------------------
    // 3) Дополнительные методы
    // ----------------------------

    /**
     * Создаёт новый тикет на сервере и (опционально) сохраняет его в БД.
     * Возвращает созданную сущность, чтобы UI мог сразу отобразить результат.
     */
    override suspend fun createTicket(
        token: String,
        userId: Long,
        subject: String,
        description: String
    ): TicketEntity {
        try {
            val response = api.createTicket(
                authorization = "Bearer $token",
                request = CreateTicketRequest(
                    subject = subject,
                    description = description
                )
            )

            // Сохраняем тикет локально, чтобы он сразу появился в UI (Flow из БД).
            val entity = response.ticket.toEntity(userIdOverride = userId)
            dao.insert(entity)

            return entity
        } catch (e: Exception) {
            throw e
        }
    }

    /**
     * Очистка локального кэша тикетов (например, при logout).
     */
    override suspend fun clearTicketsCache() {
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
     * Маппинг сетевой модели Ticket -> Room TicketEntity.
     *
     * ВАЖНО:
     * - В API Ticket.id — String, а в Room PK — Long autoGenerate. Поэтому локальный id = 0L. [file:9][file:11]
     * - В API нет userId, а в Room он обязателен (FK -> USERS.id), поэтому передаём userIdOverride. [file:11]
     * - createdAt в API приходит ISO-строкой, в Room хранится epoch millis. [file:9][file:11]
     */
    private fun Ticket.toEntity(userIdOverride: Long = 0L): TicketEntity {
        val now = System.currentTimeMillis()

        val createdAtMillis = parseIsoToMillisOrNow(this.createdAt, now)

        return TicketEntity(
            id = 0L, // PK autoGenerate
            userId = userIdOverride,
            subject = this.subject,
            description = this.description.orEmpty(),
            status = this.status ?: "OPEN",
            createdAt = createdAtMillis,
            // Сервер не отдаёт closedAt — оставляем null (можно обновлять при появлении поля).
            closedAt = null
        )
    }

    /**
     * Простой парсер ISO-строки в epoch millis.
     */
    private fun parseIsoToMillisOrNow(value: String?, fallback: Long): Long {
        if (value.isNullOrBlank()) return fallback

        // 1) Если это epoch millis (число строкой)
        value.toLongOrNull()?.let { millis ->
            return millis
        }

        // 2) Если это ISO-8601
        return try {
            Instant.parse(value).toEpochMilli()
        } catch (e: Exception) {
            fallback
        }
    }
}
