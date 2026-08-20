package dev.alimansour.smartwallet.data.repository

import dev.alimansour.smartwallet.data.local.dao.TransactionDao
import dev.alimansour.smartwallet.data.local.dao.WalletDao
import dev.alimansour.smartwallet.data.local.entity.TransactionEntity
import dev.alimansour.smartwallet.data.local.entity.WalletEntity
import dev.alimansour.smartwallet.domain.model.TransactionReceipt
import dev.alimansour.smartwallet.domain.repository.WalletRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class WalletRepositoryImpl(
    private val walletDao: WalletDao,
    private val transactionDao: TransactionDao
) : WalletRepository {

    override suspend fun getBalance(): Double {
        return walletDao.getBalance() ?: 200.0 // Default initial balance of $200.0
    }

    override fun observeBalance(): Flow<Double> {
        return walletDao.observeBalance().map { it ?: 200.0 }
    }

    override fun observeTransactions(): Flow<List<TransactionReceipt>> {
        return transactionDao.observeTransactions().map { list ->
            list.map {
                TransactionReceipt(
                    transactionId = it.transactionId,
                    recipient = it.recipient,
                    amount = it.amount,
                    remainingBalance = it.remainingBalance,
                    timestamp = it.timestamp,
                    source = it.source
                )
            }
        }
    }

    override suspend fun findTransactionByIdempotencyKey(key: String): TransactionReceipt? {
        val entity = transactionDao.findByIdempotencyKey(key) ?: return null
        return TransactionReceipt(
            transactionId = entity.transactionId,
            recipient = entity.recipient,
            amount = entity.amount,
            remainingBalance = entity.remainingBalance,
            timestamp = entity.timestamp,
            source = entity.source
        )
    }

    override suspend fun executeTransfer(
        recipient: String,
        amount: Double,
        idempotencyKey: String,
        source: String
    ): Result<TransactionReceipt> {
        val currentBalance = getBalance()
        if (currentBalance < amount) {
            return Result.failure(IllegalStateException("Insufficient balance"))
        }

        val newBalance = currentBalance - amount
        val txId = "TX_" + UUID.randomUUID().toString().take(8).uppercase()
        val timestamp = System.currentTimeMillis()

        walletDao.setBalance(WalletEntity(id = 1, balance = newBalance))
        transactionDao.insertTransaction(
            TransactionEntity(
                transactionId = txId,
                recipient = recipient,
                amount = amount,
                remainingBalance = newBalance,
                timestamp = timestamp,
                idempotencyKey = idempotencyKey,
                source = source
            )
        )

        return Result.success(
            TransactionReceipt(
                transactionId = txId,
                recipient = recipient,
                amount = amount,
                remainingBalance = newBalance,
                timestamp = timestamp,
                source = source
            )
        )
    }
}
