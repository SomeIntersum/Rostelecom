package com.example.rostelecom.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Таблица CONTRACTS.
 * Договоры пользователя (один пользователь -> много договоров).
 */
@Entity(
    tableName = "contracts",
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
data class ContractEntity(

    /** PK: идентификатор договора. */
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    /** FK -> USERS.id */
    @ColumnInfo(name = "user_id")
    val userId: Long,

    /** Номер договора. */
    @ColumnInfo(name = "contract_number")
    val contractNumber: String,

    /** Статус договора (строкой, как в схеме). */
    @ColumnInfo(name = "status")
    val status: String,

    /** Адрес подключения. */
    @ColumnInfo(name = "address")
    val address: String,

    /** Дата начала действия (epoch millis). */
    @ColumnInfo(name = "start_date")
    val startDate: Long,

    /** Дата/время обновления (epoch millis). */
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
