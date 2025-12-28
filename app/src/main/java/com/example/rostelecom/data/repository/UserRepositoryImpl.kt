package com.example.rostelecom.data.repository

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import android.util.Log
import com.example.rostelecom.data.dao.UserDao
import com.example.rostelecom.model.UserEntity
import com.example.rostelecom.network.LoginRequest
import com.example.rostelecom.network.RostelecomApi
import com.example.rostelecom.network.User
import com.example.rostelecom.domain.repository.UserRepository
import com.example.rostelecom.data.preference.PreferenceManager

class UserRepositoryImpl @Inject constructor(
    private val api: RostelecomApi,
    private val dao: UserDao,
    private val preferenceManager: PreferenceManager
) : UserRepository {

    private companion object {
        // Поставь false, когда появится реальный сервер
        private const val MOCK_LOGIN = false
        private const val MOCK_TOKEN = "mock-token"
    }

    // ----------------------------
    // 1) FLOW методы (данные из БД)
    // ----------------------------

    override fun getUsersFlow(): Flow<List<UserEntity>> {
        return dao.observeAll()
    }

    override fun getCurrentUserFlow(): Flow<UserEntity?> {
        return dao.observeAll().map { users -> users.firstOrNull() }
    }

    override fun getUserByIdFlow(id: Long): Flow<UserEntity?> {
        return dao.observeById(id)
    }

    // ----------------------------
    // 2) REFRESH методы (сервер -> БД)
    // ----------------------------

    override suspend fun refreshProfile(token: String) {
        if (MOCK_LOGIN) {
            // В mock-режиме просто гарантируем, что userId существует
            // (чтобы Profile/Home/Payments не ломались).
            val existingUserId = preferenceManager.getUserId()
            if (existingUserId != null) return

            val now = System.currentTimeMillis()
            val localUserId = dao.insert(
                UserEntity(
                    id = 0L,
                    phone = "79990000000",
                    passwordHash = "",
                    email = "mock@demo.ru",
                    fullName = "Mock User",
                    createdAt = now,
                    updatedAt = now
                )
            )
            preferenceManager.saveUserId(localUserId)
            return
        }

        // Реальный режим
        val response = api.getProfile(authorization = "Bearer $token")
        dao.deleteAll()
        val localUserId = dao.insert(response.user.toEntity())
        preferenceManager.saveUserId(localUserId)
    }

    // ----------------------------
    // 3) Auth / logout
    // ----------------------------

    override suspend fun login(phone: String, password: String): Result<String> {
        return try {
            val response = api.login(
                request = LoginRequest(
                    phone = phone,
                    password = password
                )
            )
            preferenceManager.saveToken(response.token)
            dao.deleteAll()
            val localUserId = dao.insert(response.user.toEntity())
            preferenceManager.saveUserId(localUserId)
            Result.success(response.token)
        } catch (e: Exception) {
            Log.e("UserRepository", "Login failed", e)
            Result.failure(e)
        }
    }

    override suspend fun logoutRemote(token: String) {
        api.logout(authorization = "Bearer $token")
    }

    override suspend fun logoutLocal() {
        preferenceManager.clearToken()
        preferenceManager.clearUserId()
        dao.deleteAll()
    }

    // ----------------------------
    // Mappers
    // ----------------------------

    private fun User.toEntity(): UserEntity {
        val now = System.currentTimeMillis()
        return UserEntity(
            id = 0L, // Room autogenerate
            phone = this.phone.orEmpty(),
            passwordHash = "",
            email = this.email.orEmpty(),
            fullName = this.name.orEmpty(),
            createdAt = now,
            updatedAt = now
        )
    }
}
