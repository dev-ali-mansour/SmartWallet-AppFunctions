package dev.alimansour.smartwallet.functions.model

import androidx.appfunctions.AppFunctionSerializable

/**
 * Response payload returned after attempting a funds transfer.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class TransferFundsResult(
    /** Status of the transfer: CONFIRMED, REQUIRES_CONFIRMATION, or FAILED. */
    val status: String,
    /** Unique transaction receipt identifier. */
    val transactionId: String? = null,
    /** The remaining wallet balance after transfer. */
    val remainingBalance: Double? = null,
    /** User-facing message or confirmation details. */
    val message: String? = null
)
