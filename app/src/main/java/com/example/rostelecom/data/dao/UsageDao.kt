package com.example.rostelecom.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.rostelecom.model.UsageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsageDao {

    // INSERT
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(usage: UsageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(usages: List<UsageEntity>): List<Long>

    // UPDATE
    @Update
    suspend fun update(usage: UsageEntity)

    // DELETE
    @Delete
    suspend fun delete(usage: UsageEntity)

    @Query("DELETE FROM usage WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM usage")
    suspend fun deleteAll()

    // SELECT (Flow)
    @Query("SELECT * FROM usage ORDER BY period_date DESC, id DESC")
    fun observeAll(): Flow<List<UsageEntity>>

    @Query("SELECT * FROM usage WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<UsageEntity?>

    /** История потребления по договору. */
    @Query("SELECT * FROM usage WHERE contract_id = :contractId ORDER BY period_date DESC, id DESC")
    fun observeByContractId(contractId: Long): Flow<List<UsageEntity>>

    /** Потребление по договору за конкретный период (epoch millis), если храните период именно так. */
    @Query("SELECT * FROM usage WHERE contract_id = :contractId AND period_date = :periodDate ORDER BY id DESC")
    fun observeByContractIdAndPeriod(contractId: Long, periodDate: Long): Flow<List<UsageEntity>>
}
