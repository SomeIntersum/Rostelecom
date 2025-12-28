package com.example.rostelecom.di

import android.content.Context
import androidx.room.Room
import com.example.rostelecom.data.RostelecomDatabase
import com.example.rostelecom.data.dao.ContractDao
import com.example.rostelecom.data.dao.UserDao
import com.example.rostelecom.data.dao.ServiceDao
import com.example.rostelecom.data.dao.PaymentDao
import com.example.rostelecom.data.dao.UsageDao
import com.example.rostelecom.data.dao.TicketDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import dagger.hilt.android.qualifiers.ApplicationContext

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): RostelecomDatabase {
        return Room.databaseBuilder(
            context,
            RostelecomDatabase::class.java,
            "rostelecom_db"
        ).build()
    }

    @Provides
    fun provideUserDao(db: RostelecomDatabase): UserDao = db.userDao()

    @Provides
    fun provideContractDao(db: RostelecomDatabase): ContractDao = db.contractDao()

    @Provides
    fun provideServiceDao(db: RostelecomDatabase): ServiceDao = db.serviceDao()

    @Provides
    fun providePaymentDao(db: RostelecomDatabase): PaymentDao = db.paymentDao()

    @Provides
    fun provideUsageDao(db: RostelecomDatabase): UsageDao = db.usageDao()

    @Provides
    fun provideTicketDao(db: RostelecomDatabase): TicketDao = db.ticketDao()
}
