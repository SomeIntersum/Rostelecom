package com.example.rostelecom.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.rostelecom.model.UserEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO для таблицы USERS (UserEntity).
 * Все методы записи (insert/update/delete) — suspend.
 * Все методы чтения (select) — Flow, чтобы удобно наблюдать изменения в UI.
 */
@Dao
interface UserDao {

    // ----------------------------
    // INSERT
    // ----------------------------

    /** Вставить/обновить пользователя (по конфликту заменяем запись). */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity): Long

    /** Вставить/обновить список пользователей. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(users: List<UserEntity>): List<Long>

    // ----------------------------
    // UPDATE
    // ----------------------------

    /** Обновить пользователя. */
    @Update
    suspend fun update(user: UserEntity)

    // ----------------------------
    // DELETE
    // ----------------------------

    /** Удалить пользователя по сущности. */
    @Delete
    suspend fun delete(user: UserEntity)

    /** Удалить пользователя по id. */
    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteById(id: Long)

    /** Очистить таблицу пользователей. */
    @Query("DELETE FROM users")
    suspend fun deleteAll()

    // ----------------------------
    // SELECT (Flow)
    // ----------------------------

    /** Наблюдать список всех пользователей. */
    @Query("SELECT * FROM users ORDER BY id DESC")
    fun observeAll(): Flow<List<UserEntity>>

    /** Наблюдать пользователя по id. */
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<UserEntity?>

    /** Наблюдать пользователя по номеру телефона. */
    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    fun observeByPhone(phone: String): Flow<UserEntity?>
}
