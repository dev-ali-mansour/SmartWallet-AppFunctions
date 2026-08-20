package dev.alimansour.smartwallet.domain.usecase

import dev.alimansour.smartwallet.domain.repository.WalletRepository

class GetBalanceUseCase(private val walletRepository: WalletRepository) {
    suspend operator fun invoke(): Double = walletRepository.getBalance()
}
