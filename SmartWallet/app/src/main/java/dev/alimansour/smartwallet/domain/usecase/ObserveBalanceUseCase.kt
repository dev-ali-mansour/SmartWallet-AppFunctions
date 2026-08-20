package dev.alimansour.smartwallet.domain.usecase

import dev.alimansour.smartwallet.domain.model.TransactionReceipt
import dev.alimansour.smartwallet.domain.repository.WalletRepository
import kotlinx.coroutines.flow.Flow

class ObserveBalanceUseCase(private val walletRepository: WalletRepository) {
    operator fun invoke(): Flow<Double> = walletRepository.observeBalance()
    fun observeTransactions(): Flow<List<TransactionReceipt>> = walletRepository.observeTransactions()
}
