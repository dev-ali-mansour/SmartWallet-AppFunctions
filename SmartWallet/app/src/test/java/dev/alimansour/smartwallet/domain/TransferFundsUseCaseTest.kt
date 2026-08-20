package dev.alimansour.smartwallet.domain

import dev.alimansour.smartwallet.domain.model.DomainResult
import dev.alimansour.smartwallet.domain.model.TransactionReceipt
import dev.alimansour.smartwallet.domain.model.TransferCommand
import dev.alimansour.smartwallet.domain.repository.WalletRepository
import dev.alimansour.smartwallet.domain.usecase.TransferFundsUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TransferFundsUseCaseTest {

    private class FakeWalletRepository(var balance: Double = 150.0) : WalletRepository {
        val executedTransactions = mutableMapOf<String, TransactionReceipt>()

        override suspend fun getBalance(): Double = balance
        override fun observeBalance(): Flow<Double> = flowOf(balance)
        override fun observeTransactions(): Flow<List<TransactionReceipt>> = flowOf(executedTransactions.values.toList())
        override suspend fun findTransactionByIdempotencyKey(key: String): TransactionReceipt? = executedTransactions[key]

        override suspend fun executeTransfer(
            recipient: String,
            amount: Double,
            idempotencyKey: String,
            source: String
        ): Result<TransactionReceipt> {
            balance -= amount
            val receipt = TransactionReceipt(
                transactionId = "TX_TEST_1",
                recipient = recipient,
                amount = amount,
                remainingBalance = balance,
                timestamp = 1000L,
                source = source
            )
            executedTransactions[idempotencyKey] = receipt
            return Result.success(receipt)
        }
    }

    @Test
    fun `transfer fails when amount is zero or negative`() = runTest {
        val repo = FakeWalletRepository(100.0)
        val useCase = TransferFundsUseCase(repo)

        val result = useCase(TransferCommand(recipient = "Omar", amount = -10.0, idempotencyKey = "k1"))

        assertTrue(result is DomainResult.Error)
        assertEquals("INVALID_AMOUNT", (result as DomainResult.Error).code)
    }

    @Test
    fun `transfer fails when balance is insufficient`() = runTest {
        val repo = FakeWalletRepository(50.0)
        val useCase = TransferFundsUseCase(repo)

        val result = useCase(TransferCommand(recipient = "Omar", amount = 100.0, idempotencyKey = "k2"))

        assertTrue(result is DomainResult.Error)
        assertEquals("INSUFFICIENT_FUNDS", (result as DomainResult.Error).code)
    }

    @Test
    fun `transfer succeeds and updates balance`() = runTest {
        val repo = FakeWalletRepository(150.0)
        val useCase = TransferFundsUseCase(repo)

        val result = useCase(TransferCommand(recipient = "Sara", amount = 30.0, idempotencyKey = "k3"))

        assertTrue(result is DomainResult.Success)
        assertEquals(120.0, repo.getBalance(), 0.0)
    }

    @Test
    fun `transfer is idempotent on duplicate keys`() = runTest {
        val repo = FakeWalletRepository(150.0)
        val useCase = TransferFundsUseCase(repo)

        // First call
        useCase(TransferCommand(recipient = "Sara", amount = 30.0, idempotencyKey = "k_same"))
        assertEquals(120.0, repo.getBalance(), 0.0)

        // Second call with identical key
        val secondResult = useCase(TransferCommand(recipient = "Sara", amount = 30.0, idempotencyKey = "k_same"))
        assertTrue(secondResult is DomainResult.Success)
        // Balance remains 120.0 (not deducted twice!)
        assertEquals(120.0, repo.getBalance(), 0.0)
    }
}
