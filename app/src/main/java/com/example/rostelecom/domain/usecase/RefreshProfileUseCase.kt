package com.example.rostelecom.domain.usecase

import com.example.rostelecom.domain.repository.UserRepository
import javax.inject.Inject

class RefreshProfileUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(token: String) {
        userRepository.refreshProfile(token)
    }
}
