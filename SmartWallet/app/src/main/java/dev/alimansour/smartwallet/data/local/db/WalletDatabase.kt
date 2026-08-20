package dev.alimansour.smartwallet.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import dev.alimansour.smartwallet.data.local.dao.TransactionDao
import dev.alimansour.smartwallet.data.local.dao.WalletDao
import dev.alimansour.smartwallet.data.local.entity.TransactionEntity
import dev.alimansour.smartwallet.data.local.entity.WalletEntity

@Database(entities = [WalletEntity::class, TransactionEntity::class], version = 1, exportSchema = false)
abstract class WalletDatabase : RoomDatabase() {
    abstract fun walletDao(): WalletDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: WalletDatabase? = null

        fun getInstance(context: Context): WalletDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WalletDatabase::class.java,
                    "smart_wallet.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
