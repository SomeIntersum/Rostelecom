package com.example.rostelecom.data.repository

import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import com.example.rostelecom.data.dao.PaymentDao
import com.example.rostelecom.model.PaymentEntity
import com.example.rostelecom.network.Payment
import com.example.rostelecom.network.RostelecomApi
import com.example.rostelecom.domain.repository.PaymentRepository
import com.example.rostelecom.data.preference.PreferenceManager

class PaymentRepositoryImpl @Inject constructor(
    private val api: RostelecomApi,
    private val dao: PaymentDao,
    private val preferenceManager: PreferenceManager
) : PaymentRepository {

    // ----------------------------
    // 1) FLOW методы (данные из БД)
    // ----------------------------

    /** Все платежи из БД (реактивно). */
    override fun getPaymentsFlow(): Flow<List<PaymentEntity>> {
        return dao.observeAll()
    }

    /** Все платежи конкретного пользователя (локальный userId из Room). */
    override fun getPaymentsByUserIdFlow(userId: Long): Flow<List<PaymentEntity>> {
        return dao.observeByUserId(userId)
    }

    /** Поиск платежа по номеру счета/инвойса. */
    override fun getPaymentByInvoiceNumberFlow(invoiceNumber: String): Flow<PaymentEntity?> {
        return dao.observeByInvoiceNumber(invoiceNumber)
    }

    // ----------------------------
    // 2) REFRESH методы (сервер -> БД)
    // ----------------------------

    /**
     * Базовый refresh по шаблону.
     *
     * ВАЖНО: API /payments требует month (YYYY-MM),
     * поэтому корректный refresh — это refreshPayments(token, month, userId).
     */
    suspend fun refreshPayments(token: String) {
        try {
            throw IllegalArgumentException(
                "Для обновления платежей нужен параметр month (YYYY-MM). " +
                        "Используйте refreshPayments(token, month, userId)."
            )
        } catch (e: Exception) {
            throw e
        }
    }

    /**
     * Реальный refresh платежей:
     * - Загружает платежи за конкретный месяц
     * - Сохраняет в БД через DAO
     * - Ошибки пробрасывает наверх
     *
     * userId — локальный id пользователя из Room (FK в PaymentEntity.user_id). [file:17]
     */
    override suspend fun refreshPayments(
        token: String,
        month: String,
        userId: Long
    ) {
        try {
            val response = api.getPayments(
                authorization = "Bearer $token",
                month = month
            )

            // Простой вариант синхронизации: чистим таблицу и вставляем свежие данные.
            // Если вы хотите хранить платежи за разные месяцы/пользователей — лучше расширить DAO
            // (например deleteByUserId(...) или deleteByUserIdAndMonth(...)).
            dao.deleteAll()

            val entities = response.payments.map { it.toEntity(userId) }
            dao.insertAll(entities)
        } catch (e: Exception) {
            throw e
        }
    }

    // ----------------------------
    // 3) Дополнительные методы
    // ----------------------------

    /** Очистка локального кэша платежей (например, при logout). */
    override suspend fun clearPaymentsCache() {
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
     * Маппинг сетевой модели Payment -> Room PaymentEntity.
     *
     * ВАЖНО:
     * - В API Payment.date приходит строкой (пример: "2024-12-05"), а в БД нужен epoch millis. [file:18][file:17]
     * - В API нет userId, но в БД он обязателен (FK -> USERS.id), поэтому передаём userId параметром. [file:17]
     * - В API нет статуса/метода/инвойса в предоставленной модели, поэтому ставим дефолты.
     */
    private fun Payment.toEntity(userId: Long): PaymentEntity {
        return PaymentEntity(
            id = 0L, // PK autoGenerate
            userId = userId,
            amount = this.amount,
            date = parseApiDateToMillis(this.date),
            status = "COMPLETED",
            paymentMethod = "UNKNOWN",
            invoiceNumber = this.id // используем id платежа как суррогат invoiceNumber
        )
    }

    /**
     * Парсит дату формата "yyyy-MM-dd" -> epoch millis (начало дня в локальной таймзоне).
     * Если формат неожиданно другой — используем текущее время.
     */
    private fun parseApiDateToMillis(dateString: String): Long {
        return try {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val localDate = LocalDate.parse(dateString, formatter)
            localDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        } catch (e: DateTimeParseException) {
            System.currentTimeMillis()
        }
    }
}
