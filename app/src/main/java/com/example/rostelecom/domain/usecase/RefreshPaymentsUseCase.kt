package com.example.rostelecom.domain.usecase

import com.example.rostelecom.domain.repository.PaymentRepository
import javax.inject.Inject

class RefreshPaymentsUseCase @Inject constructor(
    private val paymentRepository: PaymentRepository
) {
    suspend operator fun invoke(token: String, month: String, userId: Long) {
        paymentRepository.refreshPayments(token, month, userId)
    }
}
