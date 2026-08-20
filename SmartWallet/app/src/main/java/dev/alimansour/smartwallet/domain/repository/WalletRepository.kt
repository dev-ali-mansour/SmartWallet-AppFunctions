package dev.alimansour.smartwallet.domain.repository

import dev.alimansour.smartwallet.domain.model.TransactionReceipt
import kotlinx.coroutines.flow.Flow

interface WalletRepository {
    suspend fun getBalance(): Double
    fun observeBalance(): Flow<Double>
    fun observeTransactions(): Flow<List<TransactionReceipt>>
    suspend fun findTransactionByIdempotencyKey(key: String): TransactionReceipt?
    suspend fun executeTransfer(
        recipient: String,
        amount: Double,
        idempotencyKey: String,
        source: String
    ): Result<TransactionReceipt>
}
