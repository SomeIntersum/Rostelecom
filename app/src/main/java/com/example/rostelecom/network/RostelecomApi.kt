package com.example.rostelecom.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query


/**
 * Retrofit API для Ростелеком.
 */
interface RostelecomApi {

    // ---------- Auth ----------

    /**
     * Вход по телефону и паролю.
     */
    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): LoginResponse

    /**
     * Выход (инвалидация токена на сервере).
     */
    @POST("auth/logout")
    suspend fun logout(
        @Header("Authorization") authorization: String
    ): LogoutResponse

    // ---------- Profile ----------

    /**
     * Получение профиля текущего пользователя.
     */
    @GET("profile")
    suspend fun getProfile(
        @Header("Authorization") authorization: String
    ): ProfileResponse

    // ---------- Contracts ----------

    /**
     * Получение списка договоров пользователя.
     */
    @GET("contracts")
    suspend fun getContracts(
        @Header("Authorization") authorization: String
    ): ContractsResponse

    /**
     * Получение списка услуг по конкретному договору.
     */
    @GET("contracts/{contractId}/services")
    suspend fun getContractServices(
        @Header("Authorization") authorization: String,
        @Path("contractId") contractId: String
    ): ServicesResponse

    // ---------- Payments & Usage ----------

    /**
     * Платежи за месяц (формат month: "YYYY-MM", например "2024-12").
     */
    @GET("payments")
    suspend fun getPayments(
        @Header("Authorization") authorization: String,
        @Query("month") month: String
    ): PaymentsResponse

    /**
     * Потребление/использование за месяц по договору (формат month: "YYYY-MM").
     */
    @GET("usage")
    suspend fun getUsage(
        @Header("Authorization") authorization: String,
        @Query("contractId") contractId: String,
        @Query("month") month: String
    ): UsageResponse

    // ---------- Tickets ----------

    /**
     * Создание обращения в поддержку.
     */
    @POST("tickets")
    suspend fun createTicket(
        @Header("Authorization") authorization: String,
        @Body request: CreateTicketRequest
    ): CreateTicketResponse

    /**
     * Получение списка обращений.
     */
    @GET("tickets")
    suspend fun getTickets(
        @Header("Authorization") authorization: String
    ): TicketsResponse

    // ---------- Billing ----------

    @GET("billing/summary")
    suspend fun getBillingSummary(
        @Header("Authorization") authorization: String
    ): BillingSummaryResponse
}

/* =========================
 * Request DTO
 * ========================= */

/** POST /auth/login */
data class LoginRequest(
    val phone: String,
    val password: String
)

/** POST /tickets */
data class CreateTicketRequest(
    val subject: String,
    val description: String
)

/* =========================
 * Response DTO
 * ========================= */

data class LoginResponse(
    val token: String,
    val user: User
)

/**
 * Ответ на logout не был строго задан в ТЗ,
 * поэтому сделан минимальный DTO, который удобно расширить при необходимости.
 */
data class LogoutResponse(
    val success: Boolean = true
)

data class ProfileResponse(
    val user: User
)

data class ContractsResponse(
    val contracts: List<Contract>
)

data class ServicesResponse(
    val services: List<Service>
)

data class PaymentsResponse(
    val payments: List<Payment>
)

data class UsageResponse(
    val usage: List<Usage>
)

data class CreateTicketResponse(
    val ticket: Ticket
)

data class TicketsResponse(
    val tickets: List<Ticket>
)

/* =========================
 * Domain models (минимальные)
 * =========================
 */

data class User(
    val id: String,
    val name: String? = null,
    val phone: String? = null,
    val email: String? = null
)

data class Contract(
    val id: String,
    val number: String? = null,
    val status: String? = null,
    val address: String? = null
)

data class Service(
    val id: String,
    val name: String,
    val description: String? = null,
    val monthlyFee: Double? = null,
    val isActive: Boolean? = null
)

data class Payment(
    val id: String,
    val amount: Double,
    val date: String,           // например "2024-12-05"
    val currency: String? = null,
    val contractId: String? = null
)

data class Usage(
    val id: String,
    val type: String? = null,   // например "internet", "tv"
    val value: Double? = null,
    val unit: String? = null,   // например "GB"
    val month: String? = null   // например "2024-12"
)

data class Ticket(
    val id: String,
    val subject: String,
    val description: String? = null,
    val status: String? = null,     // например "open/closed/in_progress"
    val createdAt: String? = null   // ISO-строка даты/времени
)

data class BillingSummaryResponse(
    val balance: Double,
    val monthlyFee: Double,
    val nextPaymentDate: String, // YYYY-MM-DD
    val currency: String
)