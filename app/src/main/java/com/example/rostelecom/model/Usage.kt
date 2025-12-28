package com.example.rostelecom.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Таблица USAGE.
 * Показатели использования по договору (один договор -> много записей usage).
 */
@Entity(
    tableName = "usage",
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
data class UsageEntity(

    /** PK: идентификатор записи usage. */
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    /** FK -> CONTRACTS.id */
    @ColumnInfo(name = "contract_id")
    val contractId: Long,

    /** Тип услуги (как в схеме, строкой). */
    @ColumnInfo(name = "service_type")
    val serviceType: String,

    /** Объем использования (например, трафик/минуты/каналы и т.п.). */
    @ColumnInfo(name = "usage_amount")
    val usageAmount: Double,

    /** Единица измерения (ГБ, минуты и т.д.). */
    @ColumnInfo(name = "measurement_unit")
    val measurementUnit: String,

    /** Дата периода (например, первый день месяца) (epoch millis). */
    @ColumnInfo(name = "period_date")
    val periodDate: Long,

    /** Дата/время обновления (epoch millis). */
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
