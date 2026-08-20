package dev.alimansour.smartwallet.domain.usecase

import dev.alimansour.smartwallet.domain.model.DomainResult
import dev.alimansour.smartwallet.domain.model.TransactionReceipt
import dev.alimansour.smartwallet.domain.model.TransferCommand
import dev.alimansour.smartwallet.domain.repository.WalletRepository

class TransferFundsUseCase(private val walletRepository: WalletRepository) {

    suspend operator fun invoke(
        command: TransferCommand,
        source: String = "USER_TAP"
    ): DomainResult<TransactionReceipt> {
        // Validation: Positive amount
        if (command.amount <= 0.0) {
            return DomainResult.Error(
                code = "INVALID_AMOUNT",
                message = "Transfer amount must be greater than zero."
            )
        }

        // Validation: Recipient not blank
        if (command.recipient.isBlank()) {
            return DomainResult.Error(
                code = "INVALID_RECIPIENT",
                message = "Recipient name or address cannot be empty."
            )
        }

        // Check Idempotency
        val existing = walletRepository.findTransactionByIdempotencyKey(command.idempotencyKey)
        if (existing != null) {
            return DomainResult.Success(existing)
        }

        // Check Balance
        val currentBalance = walletRepository.getBalance()
        if (currentBalance < command.amount) {
            return DomainResult.Error(
                code = "INSUFFICIENT_FUNDS",
                message = "Current balance of $$currentBalance is insufficient for $$command.amount transfer.",
                recoverySuggestion = "Ask user if they would like to top up their account balance."
            )
        }

        // Execute via Repository
        return walletRepository.executeTransfer(
            recipient = command.recipient,
            amount = command.amount,
            idempotencyKey = command.idempotencyKey,
            source = source
        ).fold(
            onSuccess = { DomainResult.Success(it) },
            onFailure = { DomainResult.Error("TRANSACTION_FAILED", it.localizedMessage ?: "Transaction failed") }
        )
    }
}
