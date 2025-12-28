package com.example.rostelecom.domain.usecase

import com.example.rostelecom.domain.repository.*
import com.example.rostelecom.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class LogoutUseCaseTest {

    private class FakeUserRepository : UserRepository {
        var remoteCalled = false
        var localCalled = false

        override fun getUsersFlow(): Flow<List<UserEntity>> = emptyFlow()
        override fun getCurrentUserFlow(): Flow<UserEntity?> = emptyFlow()
        override fun getUserByIdFlow(id: Long): Flow<UserEntity?> = emptyFlow()

        override suspend fun refreshProfile(token: String) {}
        override suspend fun login(phone: String, password: String): Result<String> = Result.failure(Exception("n/a"))

        override suspend fun logoutRemote(token: String) { remoteCalled = true }
        override suspend fun logoutLocal() { localCalled = true }
    }

    private class FakeSessionRepository(private val token: String?) : SessionRepository {
        var cleared = false
        override fun getToken(): String? = token
        override fun clearSession() { cleared = true }
        override fun getUserId(): Long? = 1L
    }

    private class FlagContractRepo : ContractRepository {
        var cleared = false
        override fun getContractsFlow(): Flow<List<ContractEntity>> = emptyFlow()
        override fun getContractsByUserIdFlow(userId: Long): Flow<List<ContractEntity>> = emptyFlow()
        override suspend fun refreshContracts(token: String, userId: Long) {}
        override suspend fun clearContractsCache() { cleared = true }
    }

    private class FlagServiceRepo : ServiceRepository {
        var cleared = false
        override fun getServicesByContractIdFlow(contractId: Long): Flow<List<ServiceEntity>> = emptyFlow()
        override suspend fun refreshServices(token: String, localContractId: Long, contractNumberForApi: String) {}
        override suspend fun clearServicesCache() { cleared = true }
    }

    private class FlagPaymentRepo : PaymentRepository {
        var cleared = false
        override fun getPaymentsFlow(): Flow<List<PaymentEntity>> = emptyFlow()
        override fun getPaymentsByUserIdFlow(userId: Long): Flow<List<PaymentEntity>> = emptyFlow()
        override fun getPaymentByInvoiceNumberFlow(invoiceNumber: String): Flow<PaymentEntity?> = emptyFlow()
        override suspend fun refreshPayments(token: String, month: String, userId: Long) {}
        override suspend fun clearPaymentsCache() { cleared = true }
    }

    private class FlagUsageRepo : UsageRepository {
        var cleared = false
        override fun getUsageFlow(): Flow<List<UsageEntity>> = emptyFlow()
        override fun getUsageByContractIdFlow(contractId: Long): Flow<List<UsageEntity>> = emptyFlow()
        override fun getUsageByContractIdAndPeriodFlow(contractId: Long, periodDate: Long): Flow<List<UsageEntity>> = emptyFlow()
        override suspend fun refreshUsage(token: String, contractId: String, month: String) {}
        override suspend fun clearUsageCache() { cleared = true }
    }

    private class FlagTicketRepo : TicketRepository {
        var cleared = false
        override fun getTicketsByUserIdFlow(userId: Long): Flow<List<TicketEntity>> = emptyFlow()
        override suspend fun refreshTickets(token: String) {}
        override suspend fun createTicket(token: String, userId: Long, subject: String, description: String): TicketEntity {
            throw UnsupportedOperationException("not used")
        }
        override suspend fun clearTicketsCache() { cleared = true }
    }

    @Test
    fun `logout clears session and caches`() = runTest {
        val userRepo = FakeUserRepository()
        val sessionRepo = FakeSessionRepository(token = "jwt")
        val contractRepo = FlagContractRepo()
        val serviceRepo = FlagServiceRepo()
        val paymentRepo = FlagPaymentRepo()
        val usageRepo = FlagUsageRepo()
        val ticketRepo = FlagTicketRepo()

        val useCase = LogoutUseCase(
            userRepository = userRepo,
            contractRepository = contractRepo,
            serviceRepository = serviceRepo,
            paymentRepository = paymentRepo,
            usageRepository = usageRepo,
            ticketRepository = ticketRepo,
            sessionRepository = sessionRepo
        )

        useCase()

        assertTrue(userRepo.remoteCalled)
        assertTrue(userRepo.localCalled)

        assertTrue(contractRepo.cleared)
        assertTrue(serviceRepo.cleared)
        assertTrue(paymentRepo.cleared)
        assertTrue(usageRepo.cleared)
        assertTrue(ticketRepo.cleared)
    }
}
