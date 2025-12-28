package com.example.rostelecom.domain.usecase

import com.example.rostelecom.domain.repository.UserRepository
import com.example.rostelecom.model.UserEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCurrentUserUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    operator fun invoke(): Flow<UserEntity?> = userRepository.getCurrentUserFlow()
}
