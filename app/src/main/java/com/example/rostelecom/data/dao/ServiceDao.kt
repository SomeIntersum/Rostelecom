package com.example.rostelecom.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.rostelecom.model.ServiceEntity
import kotlinx.coroutines.flow.Flow
@Dao
interface ServiceDao {

    // INSERT
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(service: ServiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(services: List<ServiceEntity>): List<Long>

    // UPDATE
    @Update
    suspend fun update(service: ServiceEntity)

    // DELETE
    @Delete
    suspend fun delete(service: ServiceEntity)

    @Query("DELETE FROM services WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM services")
    suspend fun deleteAll()

    // SELECT (Flow)
    @Query("SELECT * FROM services ORDER BY id DESC")
    fun observeAll(): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<ServiceEntity?>

    /** Все услуги по договору. */
    @Query("SELECT * FROM services WHERE contract_id = :contractId ORDER BY id DESC")
    fun observeByContractId(contractId: Long): Flow<List<ServiceEntity>>

    /** Услуги по договору и статусу (например, ACTIVE/SUSPENDED). */
    @Query("SELECT * FROM services WHERE contract_id = :contractId AND status = :status ORDER BY id DESC")
    fun observeByContractIdAndStatus(contractId: Long, status: String): Flow<List<ServiceEntity>>
}