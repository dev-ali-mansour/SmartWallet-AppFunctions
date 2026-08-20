package dev.alimansour.smartwallet.ui.wallet

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.alimansour.smartwallet.domain.model.TransactionReceipt
import dev.alimansour.smartwallet.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(viewModel: WalletViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var recipient by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SmartWallet • AppFunctions Demo", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSurface,
                    titleContentColor = TextPrimary
                )
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        when (val ui = state) {
            is WalletUiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GreenPrimary)
                }
            }
            is WalletUiState.Content -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Balance Card
                    item {
                        BalanceCard(balance = ui.balance)
                    }

                    // 2. Dual Ingress Badge
                    item {
                        DualIngressBadge()
                    }

                    // 3. Quick Send Money Form
                    item {
                        SendMoneyCard(
                            recipient = recipient,
                            onRecipientChange = { recipient = it },
                            amount = amountText,
                            onAmountChange = { amountText = it },
                            onSendClick = {
                                val amt = amountText.toDoubleOrNull() ?: 0.0
                                if (recipient.isNotBlank() && amt > 0) {
                                    viewModel.sendMoney(recipient, amt) { msg ->
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        recipient = ""
                                        amountText = ""
                                    }
                                }
                            }
                        )
                    }

                    // 4. Transactions Title
                    item {
                        Text(
                            text = "Live Activity & Transactions",
                            style = MaterialTheme.typography.headlineMedium,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    // 5. Transaction Items
                    if (ui.transactions.isEmpty()) {
                        item {
                            Text(
                                text = "No transactions yet. Trigger via UI or ADB AppFunction!",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    } else {
                        items(ui.transactions) { tx ->
                            TransactionItem(tx)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BalanceCard(balance: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Available Balance", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "$${"%.2f".format(balance)}",
                style = MaterialTheme.typography.headlineLarge,
                color = GreenPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text("Reactive Room Flow • Updates headlessly on AI Ingress", fontSize = 12.sp, color = TextSecondary)
        }
    }
}

@Composable
fun DualIngressBadge() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardBackground, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.TouchApp, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("User UI Channel", fontSize = 12.sp, color = TextPrimary)
        }
        Text("•", color = TextSecondary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.SmartToy, contentDescription = null, tint = AccentOrange, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Agent AppFunction Channel", fontSize = 12.sp, color = TextPrimary)
        }
    }
}

@Composable
fun SendMoneyCard(
    recipient: String,
    onRecipientChange: (String) -> Unit,
    amount: String,
    onAmountChange: (String) -> Unit,
    onSendClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Manual Transfer (UI Client)", style = MaterialTheme.typography.headlineMedium, fontSize = 16.sp)

            OutlinedTextField(
                value = recipient,
                onValueChange = onRecipientChange,
                label = { Text("Recipient (e.g. Omar)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = amount,
                onValueChange = onAmountChange,
                label = { Text("Amount ($)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = onSendClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Transfer Funds", color = DarkBackground, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun TransactionItem(tx: TransactionReceipt) {
    val isAgent = tx.source.contains("AGENT")
    val dateStr = remember(tx.timestamp) {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(tx.timestamp))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(if (isAgent) AccentOrange.copy(alpha = 0.2f) else AccentBlue.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isAgent) Icons.Default.SmartToy else Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = if (isAgent) AccentOrange else AccentBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(text = "Sent to ${tx.recipient}", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text(
                        text = if (isAgent) "Triggered by AI Agent • $dateStr" else "Triggered by Manual Tap • $dateStr",
                        fontSize = 11.sp,
                        color = if (isAgent) AccentOrange else TextSecondary
                    )
                }
            }
            Text(
                text = "-$${"%.2f".format(tx.amount)}",
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFF5252),
                fontSize = 16.sp
            )
        }
    }
}
