package dev.alimansour.smartwallet.functions.model

import androidx.appfunctions.AppFunctionSerializable

/**
 * Response payload with current wallet balance.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class WalletBalanceResult(
    /** The current available balance in USD. */
    val availableBalance: Double,
    /** Currency code. */
    val currency: String? = null
)
