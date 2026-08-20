package dev.alimansour.smartwallet.functions.model

import androidx.appfunctions.AppFunctionSerializable

/**
 * Input parameters for transferring money from user wallet.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class TransferFundsInput(
    /** The recipient contact name or account handle. */
    val recipient: String,
    /** The monetary amount in USD to transfer. */
    val amount: Double,
    /** Optional transfer note or description. */
    val note: String? = null,
    /** Unique client UUID key for idempotency deduplication. */
    val idempotencyKey: String
)
