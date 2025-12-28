package com.example.rostelecom.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.rostelecom.model.PaymentEntity
import kotlinx.coroutines.flow.Flow
@Dao
interface PaymentDao {

    // INSERT
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: PaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(payments: List<PaymentEntity>): List<Long>

    // UPDATE
    @Update
    suspend fun update(payment: PaymentEntity)

    // DELETE
    @Delete
    suspend fun delete(payment: PaymentEntity)

    @Query("DELETE FROM payments WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM payments")
    suspend fun deleteAll()

    // SELECT (Flow)
    @Query("SELECT * FROM payments ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<PaymentEntity?>

    /** Все платежи пользователя (новые сверху). */
    @Query("SELECT * FROM payments WHERE user_id = :userId ORDER BY date DESC, id DESC")
    fun observeByUserId(userId: Long): Flow<List<PaymentEntity>>

    /** Платёж по номеру счёта/инвойса (если нужно быстро найти). */
    @Query("SELECT * FROM payments WHERE invoice_number = :invoiceNumber LIMIT 1")
    fun observeByInvoiceNumber(invoiceNumber: String): Flow<PaymentEntity?>
}