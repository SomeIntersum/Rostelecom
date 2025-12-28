package com.example.rostelecom.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.rostelecom.data.dao.ContractDao
import com.example.rostelecom.data.dao.PaymentDao
import com.example.rostelecom.data.dao.ServiceDao
import com.example.rostelecom.data.dao.TicketDao
import com.example.rostelecom.data.dao.UsageDao
import com.example.rostelecom.data.dao.UserDao
import com.example.rostelecom.model.ContractEntity
import com.example.rostelecom.model.PaymentEntity
import com.example.rostelecom.model.ServiceEntity
import com.example.rostelecom.model.TicketEntity
import com.example.rostelecom.model.UsageEntity
import com.example.rostelecom.model.UserEntity

/**
 * Room Database проекта.
 *
 * Содержит:
 * - список таблиц (entities)
 * - методы доступа к DAO
 *
 * Важно: создание инстанса базы (Room.databaseBuilder / Hilt-провайдер) делается отдельно.
 */
@Database(
    entities = [
        UserEntity::class,
        ContractEntity::class,
        ServiceEntity::class,
        PaymentEntity::class,
        UsageEntity::class,
        TicketEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RostelecomDatabase : RoomDatabase() {

    // Доступ к таблице users
    abstract fun userDao(): UserDao

    // Доступ к таблице contracts
    abstract fun contractDao(): ContractDao

    // Доступ к таблице services
    abstract fun serviceDao(): ServiceDao

    // Доступ к таблице payments
    abstract fun paymentDao(): PaymentDao

    // Доступ к таблице usage
    abstract fun usageDao(): UsageDao

    // Доступ к таблице tickets
    abstract fun ticketDao(): TicketDao
}
