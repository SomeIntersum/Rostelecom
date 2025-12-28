package com.example.rostelecom.domain.usecase

import com.example.rostelecom.domain.repository.UserRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(phone: String, password: String): Result<String> {
        return userRepository.login(phone, password)
    }
}
