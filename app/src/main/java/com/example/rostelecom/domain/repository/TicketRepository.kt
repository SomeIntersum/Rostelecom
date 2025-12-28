package com.example.rostelecom.domain.repository

import com.example.rostelecom.model.TicketEntity
import kotlinx.coroutines.flow.Flow

interface TicketRepository {
    fun getTicketsByUserIdFlow(userId: Long): Flow<List<TicketEntity>>
    suspend fun refreshTickets(token: String)
    suspend fun createTicket(token: String, userId: Long, subject: String, description: String): TicketEntity
    suspend fun clearTicketsCache()
}
