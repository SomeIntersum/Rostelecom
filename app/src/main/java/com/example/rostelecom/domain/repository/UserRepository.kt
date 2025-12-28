package com.example.rostelecom.domain.repository

import com.example.rostelecom.model.UserEntity
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getUsersFlow(): Flow<List<UserEntity>>
    fun getCurrentUserFlow(): Flow<UserEntity?>
    fun getUserByIdFlow(id: Long): Flow<UserEntity?>

    suspend fun refreshProfile(token: String)

    suspend fun login(phone: String, password: String): Result<String>

    suspend fun logoutRemote(token: String)
    suspend fun logoutLocal()
}
