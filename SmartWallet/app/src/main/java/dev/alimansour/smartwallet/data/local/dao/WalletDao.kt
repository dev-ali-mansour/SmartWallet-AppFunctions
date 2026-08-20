package dev.alimansour.smartwallet.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.alimansour.smartwallet.data.local.entity.WalletEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {
    @Query("SELECT balance FROM wallet WHERE id = 1")
    fun observeBalance(): Flow<Double?>

    @Query("SELECT balance FROM wallet WHERE id = 1")
    suspend fun getBalance(): Double?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setBalance(wallet: WalletEntity)
}
