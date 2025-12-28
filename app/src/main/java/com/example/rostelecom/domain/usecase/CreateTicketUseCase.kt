package com.example.rostelecom.domain.usecase

import com.example.rostelecom.domain.repository.TicketRepository
import com.example.rostelecom.model.TicketEntity
import javax.inject.Inject

class CreateTicketUseCase @Inject constructor(
    private val ticketRepository: TicketRepository
) {
    suspend operator fun invoke(
        token: String,
        userId: Long,
        subject: String,
        description: String
    ): TicketEntity {
        return ticketRepository.createTicket(token, userId, subject, description)
    }
}
