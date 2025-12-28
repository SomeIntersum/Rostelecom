package com.example.rostelecom.domain.usecase

import com.example.rostelecom.domain.repository.*
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val userRepository: UserRepository,
    private val contractRepository: ContractRepository,
    private val serviceRepository: ServiceRepository,
    private val paymentRepository: PaymentRepository,
    private val usageRepository: UsageRepository,
    private val ticketRepository: TicketRepository,
    private val sessionRepository: SessionRepository
) {
    suspend operator fun invoke() {
        val token = sessionRepository.getToken().orEmpty()

        // 1) Remote logout - не критично, но правильно
        if (token.isNotBlank()) {
            runCatching { userRepository.logoutRemote(token) }
        }

        // 2) Local logout (чистит prefs + user table)
        userRepository.logoutLocal()

        // 3) Очистка кешей
        contractRepository.clearContractsCache()
        serviceRepository.clearServicesCache()
        paymentRepository.clearPaymentsCache()
        usageRepository.clearUsageCache()
        ticketRepository.clearTicketsCache()
    }
}
