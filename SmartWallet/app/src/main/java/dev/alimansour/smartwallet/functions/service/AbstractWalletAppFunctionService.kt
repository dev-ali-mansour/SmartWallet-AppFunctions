package dev.alimansour.smartwallet.functions.service

import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import dev.alimansour.smartwallet.data.local.db.WalletDatabase
import dev.alimansour.smartwallet.data.repository.WalletRepositoryImpl
import dev.alimansour.smartwallet.domain.model.DomainResult
import dev.alimansour.smartwallet.domain.model.TransferCommand
import dev.alimansour.smartwallet.domain.usecase.GetBalanceUseCase
import dev.alimansour.smartwallet.domain.usecase.TransferFundsUseCase
import dev.alimansour.smartwallet.functions.model.TransferFundsInput
import dev.alimansour.smartwallet.functions.model.TransferFundsResult
import dev.alimansour.smartwallet.functions.model.WalletBalanceResult

/**
 * Entry point service declared for KSP code generation in androidx.appfunctions 1.0.0-alpha10.
 * KSP generates concrete WalletAppFunctionService.
 */
@RequiresApi(36)
@AppFunctionServiceEntryPoint(
    serviceName = "WalletAppFunctionService",
    appFunctionXmlFileName = "wallet_app_function_service",
)
abstract class AbstractWalletAppFunctionService : AppFunctionService() {

    private val repository by lazy {
        val db = WalletDatabase.getInstance(applicationContext)
        WalletRepositoryImpl(db.walletDao(), db.transactionDao())
    }
    private val getBalanceUseCase by lazy { GetBalanceUseCase(repository) }
    private val transferFundsUseCase by lazy { TransferFundsUseCase(repository) }

    /**
     * Retrieves the current available wallet balance.
     *
     * @return Current available balance in USD.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun getWalletBalance(): WalletBalanceResult {
        val balance = getBalanceUseCase()
        return WalletBalanceResult(availableBalance = balance)
    }

    /**
     * Transfers money from the user's primary wallet to a recipient.
     *
     * @param params Recipient, amount, and idempotency key.
     * @return Execution receipt with transaction status.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun transferFunds(params: TransferFundsInput): TransferFundsResult {
        val command = TransferCommand(
            recipient = params.recipient,
            amount = params.amount,
            note = params.note,
            idempotencyKey = params.idempotencyKey
        )

        return when (val result = transferFundsUseCase(command, source = "AGENT_CALLER")) {
            is DomainResult.Success -> TransferFundsResult(
                status = "CONFIRMED",
                transactionId = result.value.transactionId,
                remainingBalance = result.value.remainingBalance,
                message = "Successfully transferred to ${params.recipient}."
            )
            is DomainResult.Error -> TransferFundsResult(
                status = "FAILED",
                message = result.message
            )
        }
    }
}
