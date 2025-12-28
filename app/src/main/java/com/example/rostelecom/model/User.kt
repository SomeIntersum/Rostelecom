package com.example.rostelecom.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Таблица USERS.
 * Хранит учетные данные и базовый профиль пользователя.
 */
@Entity(tableName = "users")
data class UserEntity(

    /** PK: идентификатор пользователя. */
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    /** Телефон пользователя (логин/контакт). */
    @ColumnInfo(name = "phone")
    val phone: String,

    /** Хэш пароля (не хранить пароль в открытом виде). */
    @ColumnInfo(name = "password_hash")
    val passwordHash: String,

    /** Email пользователя. */
    @ColumnInfo(name = "email")
    val email: String,

    /** ФИО пользователя. */
    @ColumnInfo(name = "full_name")
    val fullName: String,

    /** Дата/время создания записи (epoch millis). */
    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    /** Дата/время последнего обновления записи (epoch millis). */
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
