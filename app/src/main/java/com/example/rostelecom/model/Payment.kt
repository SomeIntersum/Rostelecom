package com.example.rostelecom.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Таблица PAYMENTS.
 * Платежи пользователя (один пользователь -> много платежей).
 */
@Entity(
    tableName = "payments",
    indices = [Index(value = ["user_id"])],
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE
        )
    ]
)
data class PaymentEntity(

    /** PK: идентификатор платежа. */
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    /** FK -> USERS.id */
    @ColumnInfo(name = "user_id")
    val userId: Long,

    /** Сумма платежа. */
    @ColumnInfo(name = "amount")
    val amount: Double,

    /** Дата/время платежа (epoch millis). */
    @ColumnInfo(name = "date")
    val date: Long,

    /** Статус платежа. */
    @ColumnInfo(name = "status")
    val status: String,

    /** Способ оплаты. */
    @ColumnInfo(name = "payment_method")
    val paymentMethod: String,

    /** Номер счета/инвойса. */
    @ColumnInfo(name = "invoice_number")
    val invoiceNumber: String
)
