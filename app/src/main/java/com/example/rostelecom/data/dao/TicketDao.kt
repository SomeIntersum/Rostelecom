package com.example.rostelecom.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.rostelecom.model.TicketEntity
import kotlinx.coroutines.flow.Flow
@Dao
interface TicketDao {

    // INSERT
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ticket: TicketEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tickets: List<TicketEntity>): List<Long>

    // UPDATE
    @Update
    suspend fun update(ticket: TicketEntity)

    // DELETE
    @Delete
    suspend fun delete(ticket: TicketEntity)

    @Query("DELETE FROM tickets WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM tickets")
    suspend fun deleteAll()

    // SELECT (Flow)
    @Query("SELECT * FROM tickets ORDER BY created_at DESC, id DESC")
    fun observeAll(): Flow<List<TicketEntity>>

    @Query("SELECT * FROM tickets WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<TicketEntity?>

    /** Все заявки пользователя (новые сверху). */
    @Query("SELECT * FROM tickets WHERE user_id = :userId ORDER BY created_at DESC, id DESC")
    fun observeByUserId(userId: Long): Flow<List<TicketEntity>>

    /** Заявки пользователя с фильтром по статусу (например, OPEN/IN_PROGRESS/CLOSED). */
    @Query("SELECT * FROM tickets WHERE user_id = :userId AND status = :status ORDER BY created_at DESC, id DESC")
    fun observeByUserIdAndStatus(userId: Long, status: String): Flow<List<TicketEntity>>
}