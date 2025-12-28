package com.example.rostelecom.domain.repository

import com.example.rostelecom.domain.model.BillingSummary

interface BillingRepository {
    suspend fun getSummary(token: String): BillingSummary
}
