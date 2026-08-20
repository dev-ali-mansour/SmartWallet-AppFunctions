package dev.alimansour.smartwallet.ui.wallet

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.alimansour.smartwallet.data.local.db.WalletDatabase
import dev.alimansour.smartwallet.data.repository.WalletRepositoryImpl
import dev.alimansour.smartwallet.domain.model.DomainResult
import dev.alimansour.smartwallet.domain.model.TransferCommand
import dev.alimansour.smartwallet.domain.usecase.ObserveBalanceUseCase
import dev.alimansour.smartwallet.domain.usecase.TransferFundsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class WalletViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WalletRepositoryImpl
    private val observeBalanceUseCase: ObserveBalanceUseCase
    private val transferFundsUseCase: TransferFundsUseCase

    init {
        val db = WalletDatabase.getInstance(application)
        repository = WalletRepositoryImpl(db.walletDao(), db.transactionDao())
        observeBalanceUseCase = ObserveBalanceUseCase(repository)
        transferFundsUseCase = TransferFundsUseCase(repository)
    }

    private val lastAgentAction = MutableStateFlow<String?>(null)

    val uiState: StateFlow<WalletUiState> = combine(
        observeBalanceUseCase(),
        observeBalanceUseCase.observeTransactions(),
        lastAgentAction
    ) { balance, transactions, agentAction ->
        WalletUiState.Content(
            balance = balance,
            transactions = transactions,
            lastAgentAction = agentAction
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WalletUiState.Loading
    )

    fun sendMoney(recipient: String, amount: Double, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val command = TransferCommand(
                recipient = recipient,
                amount = amount,
                idempotencyKey = UUID.randomUUID().toString()
            )
            when (val result = transferFundsUseCase(command, source = "USER_TAP")) {
                is DomainResult.Success -> onResult("Transferred $$amount to $recipient successfully!")
                is DomainResult.Error -> onResult("Error: ${result.message}")
            }
        }
    }
}
