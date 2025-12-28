package com.example.rostelecom.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Таблица SERVICES.
 * Услуги в рамках договора (один договор -> много услуг).
 */
@Entity(
    tableName = "services",
    indices = [Index(value = ["contract_id"])],
    foreignKeys = [
        ForeignKey(
            entity = ContractEntity::class,
            parentColumns = ["id"],
            childColumns = ["contract_id"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE
        )
    ]
)
data class ServiceEntity(

    /** PK: идентификатор услуги. */
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    /** FK -> CONTRACTS.id */
    @ColumnInfo(name = "contract_id")
    val contractId: Long,

    /** Название услуги (тариф/опция). */
    @ColumnInfo(name = "service_name")
    val serviceName: String,

    /** Тип услуги: Internet/TV/Phone (строго как в схеме). */
    @ColumnInfo(name = "service_type")
    val serviceType: String,

    /** Статус услуги. */
    @ColumnInfo(name = "status")
    val status: String,

    /** Ежемесячная стоимость. */
    @ColumnInfo(name = "monthly_fee")
    val monthlyFee: Double,

    /** Дата/время обновления (epoch millis). */
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
