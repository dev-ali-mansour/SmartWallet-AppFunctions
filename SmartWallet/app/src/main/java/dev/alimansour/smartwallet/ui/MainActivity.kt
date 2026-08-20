package dev.alimansour.smartwallet.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import dev.alimansour.smartwallet.ui.theme.SmartWalletTheme
import dev.alimansour.smartwallet.ui.wallet.WalletScreen
import dev.alimansour.smartwallet.ui.wallet.WalletViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: WalletViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartWalletTheme {
                WalletScreen(viewModel = viewModel)
            }
        }
    }
}
