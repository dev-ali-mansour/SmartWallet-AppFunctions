package dev.alimansour.smartwallet.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val transactionId: String,
    val recipient: String,
    val amount: Double,
    val remainingBalance: Double,
    val timestamp: Long,
    val idempotencyKey: String,
    val source: String
)
