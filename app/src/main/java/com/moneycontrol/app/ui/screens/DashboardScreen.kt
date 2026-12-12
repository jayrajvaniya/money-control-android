package com.moneycontrol.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import android.content.ComponentName
import android.content.Intent
import android.provider.Settings as SystemSettings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneycontrol.app.data.TransactionType
import com.moneycontrol.app.ui.components.CategoryPieChart
import com.moneycontrol.app.ui.components.TargetProgressBar
import com.moneycontrol.app.ui.theme.*
import com.moneycontrol.app.viewmodel.MainViewModel

@Composable
fun DashboardScreen(viewModel: MainViewModel) {
    // Wrap flow generators in remember to prevent infinite database querying lag
    val categoryDataFlow = remember { viewModel.monthlyExpenseByCategory() }
    val categoryData by categoryDataFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val targets by viewModel.activeTargets.collectAsStateWithLifecycle()
    val recentTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()

    val cashBalance by viewModel.cashBalance.collectAsStateWithLifecycle()
    val upiBalance by viewModel.upiBalance.collectAsStateWithLifecycle()
    val totalBalance by viewModel.totalBalance.collectAsStateWithLifecycle()

    var showSettings by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Dashboard", style = MaterialTheme.typography.headlineMedium, color = TextOnDark, fontWeight = FontWeight.Bold)
                IconButton(onClick = { showSettings = true }) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = TextOnDark
                    )
                }
            }
        }

        item {
            BalanceHeroCard(totalBalance = totalBalance, cashBalance = cashBalance, upiBalance = upiBalance)
        }

        item {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Surface1)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Spending breakdown", style = MaterialTheme.typography.titleMedium, color = TextOnDark)
                    Spacer(Modifier.height(12.dp))
                    CategoryPieChart(data = categoryData)
                }
            }
        }

        if (targets.isNotEmpty()) {
            item {
                Text("Targets", style = MaterialTheme.typography.titleLarge, color = TextOnDark)
            }
            items(targets, key = { it.id }) { target ->
                val spendFlow = remember(target.id) { viewModel.spendForTarget(target) }
                val spend by spendFlow.collectAsStateWithLifecycle(initialValue = 0.0)
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface1)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(target.name, fontWeight = FontWeight.SemiBold, color = TextOnDark)
                            Text("₹${spend.toInt()} / ₹${target.limitAmount.toInt()}", color = TextMuted)
                        }
                        Spacer(Modifier.height(10.dp))
                        TargetProgressBar(progress = (spend / target.limitAmount).toFloat())
                    }
                }
            }
        }

        item {
            Text("Recent activity", style = MaterialTheme.typography.titleLarge, color = TextOnDark)
        }
        items(recentTransactions.take(10), key = { it.id }) { t ->
            val isExpense = t.type == TransactionType.EXPENSE
            val tint = if (isExpense) Coral else Mint
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Surface1)
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(tint.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (isExpense) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(t.category, fontWeight = FontWeight.SemiBold, color = TextOnDark)
                            if (t.note.isNotBlank()) Text(t.note, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${if (isExpense) "-" else "+"}₹${t.amount}",
                            color = tint,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = { viewModel.deleteTransaction(t) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete transaction",
                                tint = Coral.copy(alpha = 0.8f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSettings) {
        val context = androidx.compose.ui.platform.LocalContext.current
        var isEnabled by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            val cn = ComponentName(context, com.moneycontrol.app.notification.UpiNotificationListener::class.java)
            val flat = SystemSettings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            isEnabled = flat != null && flat.contains(cn.flattenToString())
        }

        val initCashVal by viewModel.initialCash.collectAsStateWithLifecycle()
        val initUpiVal by viewModel.initialUpi.collectAsStateWithLifecycle()

        var cashInput by remember(initCashVal) { mutableStateOf(initCashVal.toString()) }
        var upiInput by remember(initUpiVal) { mutableStateOf(initUpiVal.toString()) }

        var showDeleteConfirm by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showSettings = false },
            containerColor = Surface1,
            titleContentColor = TextOnDark,
            textContentColor = TextOnDark,
            title = { Text("Settings & Data Management") },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Surface2),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Automatic Bank & UPI Tracking", fontWeight = FontWeight.Bold, color = TextOnDark)
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Status: ", color = TextMuted)
                                    Text(
                                        text = if (isEnabled) "Active" else "Disabled",
                                        color = if (isEnabled) Mint else Coral,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "Detects transactions from banking SMS and UPI notifications (Google Pay, PhonePe, Paytm).",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                if (!isEnabled) {
                                    Spacer(Modifier.height(10.dp))
                                    Button(
                                        onClick = {
                                            try {
                                                context.startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
                                            } catch (e: Exception) {
                                                context.startActivity(Intent(SystemSettings.ACTION_SETTINGS))
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Violet),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Grant Notification Access", color = androidx.compose.ui.graphics.Color.White)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Surface2),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Set Starting Balances", fontWeight = FontWeight.Bold, color = TextOnDark)
                                OutlinedTextField(
                                    value = cashInput,
                                    onValueChange = { cashInput = it.filter { c -> c.isDigit() || c == '.' } },
                                    label = { Text("Starting Cash (₹)", color = TextMuted) },
                                    colors = darkFieldColors(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = upiInput,
                                    onValueChange = { upiInput = it.filter { c -> c.isDigit() || c == '.' } },
                                    label = { Text("Starting UPI / Online (₹)", color = TextMuted) },
                                    colors = darkFieldColors(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(4.dp))
                                Button(
                                    onClick = {
                                        val cash = cashInput.toDoubleOrNull() ?: 0.0
                                        val upi = upiInput.toDoubleOrNull() ?: 0.0
                                        viewModel.updateInitialBalances(cash, upi)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Mint),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Save Balances", color = AppBackground, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Surface2),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Danger Zone", fontWeight = FontWeight.Bold, color = Coral)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Permanently erase all transaction history. This cannot be undone.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = { showDeleteConfirm = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Coral),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Delete History", color = androidx.compose.ui.graphics.Color.White)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettings = false }) {
                    Text("Close", color = Mint)
                }
            }
        )

        if (showDeleteConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                containerColor = Surface1,
                titleContentColor = TextOnDark,
                textContentColor = TextOnDark,
                title = { Text("Delete All History?") },
                text = { Text("Are you sure you want to delete all transaction records? This will also reset your budget tracking progress.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.clearAllTransactions()
                            showDeleteConfirm = false
                            showSettings = false
                        }
                    ) {
                        Text("Delete", color = Coral, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) {
                        Text("Cancel", color = TextMuted)
                    }
                }
            )
        }
    }
}

@Composable
private fun BalanceHeroCard(totalBalance: Double, cashBalance: Double, upiBalance: Double) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Mint)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text("Total balance", color = AppBackground.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.height(2.dp))
            Text(
                "₹${totalBalance.toInt()}",
                color = AppBackground,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(AppBackground.copy(alpha = 0.12f), shape = RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Column {
                        Text("Cash Wallet", color = AppBackground.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
                        Text("₹${cashBalance.toInt()}", color = AppBackground, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(AppBackground.copy(alpha = 0.12f), shape = RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Column {
                        Text("UPI / Online", color = AppBackground.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
                        Text("₹${upiBalance.toInt()}", color = AppBackground, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun darkFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Surface1,
    unfocusedContainerColor = Surface1,
    focusedTextColor = TextOnDark,
    unfocusedTextColor = TextOnDark,
    focusedBorderColor = Violet,
    unfocusedBorderColor = Surface2,
    focusedLabelColor = Violet,
    unfocusedLabelColor = TextMuted,
    cursorColor = Mint
)
