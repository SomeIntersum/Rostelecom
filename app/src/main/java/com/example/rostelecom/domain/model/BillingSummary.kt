package com.example.rostelecom.domain.model

data class BillingSummary(
    val balance: Double,
    val currency: String = "RUB",
    val monthlyFee: Double,
    val nextPaymentDate: String // "YYYY-MM-DD"
)
