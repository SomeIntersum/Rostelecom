package com.example.rostelecom.domain.usecase

import com.example.rostelecom.domain.repository.UserRepository
import com.example.rostelecom.model.UserEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LoginUseCaseTest {

    private class FakeUserRepository(
        private val result: Result<String>
    ) : UserRepository {
        override fun getUsersFlow(): Flow<List<UserEntity>> = emptyFlow()
        override fun getCurrentUserFlow(): Flow<UserEntity?> = emptyFlow()
        override fun getUserByIdFlow(id: Long): Flow<UserEntity?> = emptyFlow()

        override suspend fun refreshProfile(token: String) {}
        override suspend fun login(phone: String, password: String): Result<String> = result
        override suspend fun logoutRemote(token: String) {}
        override suspend fun logoutLocal() {}
    }

    @Test
    fun `login success returns token`() = runTest {
        val useCase = LoginUseCase(FakeUserRepository(Result.success("jwt")))
        val res = useCase("79990000000", "123")
        assertEquals(true, res.isSuccess)
        assertEquals("jwt", res.getOrNull())
    }

    @Test
    fun `login failure returns error`() = runTest {
        val useCase = LoginUseCase(FakeUserRepository(Result.failure(RuntimeException("bad creds"))))
        val res = useCase("x", "y")
        assertEquals(true, res.isFailure)
        assertEquals("bad creds", res.exceptionOrNull()?.message)
    }
}
