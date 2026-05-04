package com.sahusuper.pocketpath.di

import android.content.Context
import androidx.room.Room
import com.sahusuper.pocketpath.data.local.TransactionDB
import com.sahusuper.pocketpath.data.local.TransactionDao
import com.sahusuper.pocketpath.data.repo.TransactionRepo
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TransactionDB {
        return Room.databaseBuilder(
            context,
            TransactionDB::class.java,
            "pocket_path_db"
        ).build()
    }

    @Provides
    fun provideTransactionDao(db: TransactionDB): TransactionDao {
        return db.transactionDao()
    }

    @Provides
    @Singleton
    fun provideTransactionRepo(dao: TransactionDao): TransactionRepo {
        return TransactionRepo(dao)
    }
}