package com.example.rostelecom.data.repository

import com.example.rostelecom.domain.model.BillingSummary
import com.example.rostelecom.domain.repository.BillingRepository
import com.example.rostelecom.network.RostelecomApi
import javax.inject.Inject

class BillingRepositoryImpl @Inject constructor(
    private val api: RostelecomApi
) : BillingRepository {

    override suspend fun getSummary(token: String): BillingSummary {
        val r = api.getBillingSummary(authorization = "Bearer $token")
        return BillingSummary(
            balance = r.balance,
            currency = r.currency ?: "RUB",
            monthlyFee = r.monthlyFee,
            nextPaymentDate = r.nextPaymentDate
        )
    }
}
