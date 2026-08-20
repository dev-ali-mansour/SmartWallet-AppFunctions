package dev.alimansour.smartwallet.domain.model

data class TransactionReceipt(
    val transactionId: String,
    val recipient: String,
    val amount: Double,
    val remainingBalance: Double,
    val timestamp: Long,
    val source: String = "MANUAL_OR_AGENT"
)
