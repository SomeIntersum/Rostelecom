package com.example.rostelecom.domain.repository

import kotlinx.coroutines.flow.Flow
import com.example.rostelecom.model.PaymentEntity

interface PaymentRepository {
    fun getPaymentsFlow(): Flow<List<PaymentEntity>>
    fun getPaymentsByUserIdFlow(userId: Long): Flow<List<PaymentEntity>>
    fun getPaymentByInvoiceNumberFlow(invoiceNumber: String): Flow<PaymentEntity?>

    suspend fun refreshPayments(token: String, month: String, userId: Long)
    suspend fun clearPaymentsCache()
}
