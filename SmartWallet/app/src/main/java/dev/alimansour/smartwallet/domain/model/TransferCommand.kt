package dev.alimansour.smartwallet.domain.model

data class TransferCommand(
    val recipient: String,
    val amount: Double,
    val note: String? = null,
    val idempotencyKey: String
)
