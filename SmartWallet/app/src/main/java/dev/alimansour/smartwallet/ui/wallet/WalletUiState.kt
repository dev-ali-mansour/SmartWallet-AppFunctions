package dev.alimansour.smartwallet.ui.wallet

import dev.alimansour.smartwallet.domain.model.TransactionReceipt

sealed interface WalletUiState {
    data object Loading : WalletUiState
    data class Content(
        val balance: Double,
        val transactions: List<TransactionReceipt>,
        val lastAgentAction: String? = null
    ) : WalletUiState
}
