package com.example.rostelecom.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.rostelecom.model.ContractEntity
import kotlinx.coroutines.flow.Flow
@Dao
interface ContractDao {

    // INSERT
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contract: ContractEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(contracts: List<ContractEntity>): List<Long>

    // UPDATE
    @Update
    suspend fun update(contract: ContractEntity)

    // DELETE
    @Delete
    suspend fun delete(contract: ContractEntity)

    @Query("DELETE FROM contracts WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM contracts")
    suspend fun deleteAll()

    // SELECT (Flow)
    @Query("SELECT * FROM contracts ORDER BY id DESC")
    fun observeAll(): Flow<List<ContractEntity>>

    @Query("SELECT * FROM contracts WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<ContractEntity?>

    /** Все договоры конкретного пользователя. */
    @Query("SELECT * FROM contracts WHERE user_id = :userId ORDER BY id DESC")
    fun observeByUserId(userId: Long): Flow<List<ContractEntity>>

    /** Договор по номеру (если номер уникален в бизнес-логике). */
    @Query("SELECT * FROM contracts WHERE contract_number = :contractNumber LIMIT 1")
    fun observeByContractNumber(contractNumber: String): Flow<ContractEntity?>
}