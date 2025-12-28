package com.example.rostelecom.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Таблица TICKETS.
 * Обращения пользователя в поддержку (один пользователь -> много тикетов).
 */
@Entity(
    tableName = "tickets",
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
data class TicketEntity(

    /** PK: идентификатор тикета. */
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    /** FK -> USERS.id */
    @ColumnInfo(name = "user_id")
    val userId: Long,

    /** Тема обращения. */
    @ColumnInfo(name = "subject")
    val subject: String,

    /** Описание проблемы. */
    @ColumnInfo(name = "description")
    val description: String,

    /** Статус тикета. */
    @ColumnInfo(name = "status")
    val status: String,

    /** Дата/время создания (epoch millis). */
    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    /** Дата/время закрытия (может быть null, если еще не закрыт). */
    @ColumnInfo(name = "closed_at")
    val closedAt: Long?
)
