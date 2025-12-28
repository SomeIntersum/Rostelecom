package com.example.rostelecom.ui.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.time.LocalDate
import java.time.format.DateTimeFormatter

fun formatRub(amount: Double): String {
    val rounded = if (amount % 1.0 == 0.0) {
        amount.toInt().toString()
    } else {
        String.format(Locale.getDefault(), "%.2f", amount)
    }
    return "$rounded ₽"
}

fun formatEpochMillisToRuDate(epochMillis: Long): String {
    return try {
        val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        sdf.format(Date(epochMillis))
    } catch (_: Exception) {
        epochMillis.toString()
    }
}

/** Переводим статус платежа в “человеческий” вид */
fun formatPaymentStatus(status: String): String {
    return when (status.trim().uppercase(Locale.getDefault())) {
        "COMPLETED", "PAID", "SUCCESS" -> "ОПЛАЧЕН"
        "PENDING", "IN_PROGRESS" -> "ОЖИДАЕТ"
        "FAILED", "ERROR" -> "ОШИБКА"
        else -> status
    }
}

fun formatServiceType(type: String): String {
    return when (type.trim().lowercase()) {
        "internet" -> "Интернет"
        "tv" -> "Телевидение"
        "phone", "telephony" -> "Телефония"
        else -> type
    }
}

fun formatYmToRuMonthTitle(ym: String): String {
    // ym = "YYYY-MM"
    return try {
        val parts = ym.split("-")
        val year = parts[0].toInt()
        val month = parts[1].toInt()

        val monthNames = arrayOf(
            "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
            "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
        )
        "${monthNames[month - 1]} $year"
    } catch (_: Exception) {
        ym
    }
}

fun formatTicketStatus(status: String): String {
    return when (status.trim().uppercase()) {
        "OPEN" -> "ОТКРЫТО"
        "IN_PROGRESS", "PROCESSING" -> "В РАБОТЕ"
        "CLOSED", "DONE" -> "ЗАКРЫТО"
        else -> status
    }
}

fun formatEpochMillisToRuDateTime(epochMillis: Long): String {
    return try {
        val sdf = java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", java.util.Locale.getDefault())
        sdf.format(java.util.Date(epochMillis))
    } catch (_: Exception) {
        epochMillis.toString()
    }
}

private val RU_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy")

fun formatIsoDateToRuDate(iso: String): String {
    return runCatching {
        LocalDate.parse(iso).format(RU_DATE)
    }.getOrDefault(iso)
}