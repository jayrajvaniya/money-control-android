package com.moneycontrol.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneycontrol.app.data.LendingDirection
import com.moneycontrol.app.ui.theme.*
import com.moneycontrol.app.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LendingScreen(viewModel: MainViewModel) {
    val records by viewModel.allLending.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    val totalOwedToYou = records.filter { it.direction == LendingDirection.LENT && !it.isSettled }.sumOf { it.amount }
    val totalYouOwe = records.filter { it.direction == LendingDirection.BORROWED && !it.isSettled }.sumOf { it.amount }

    Scaffold(
        containerColor = AppBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = Violet,
                contentColor = androidx.compose.ui.graphics.Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add record")
            }
        }
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .background(AppBackground)
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Give & take", style = MaterialTheme.typography.headlineMedium, color = TextOnDark) }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(
                        Modifier.weight(1f), shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Surface1)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Owed to you", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text("₹${totalOwedToYou.toInt()}", color = Mint, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                    Card(
                        Modifier.weight(1f), shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Surface1)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("You owe", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text("₹${totalYouOwe.toInt()}", color = Coral, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }

            if (records.isEmpty()) {
                item { Text("No records yet. Tap + to log money you gave or borrowed.", color = TextMuted) }
            }

            items(records, key = { it.id }) { record ->
                val lent = record.direction == LendingDirection.LENT
                val tint = if (lent) Mint else Coral
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface1)
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(Surface2, shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    record.personName.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString(""),
                                    color = TextOnDark,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(record.personName, fontWeight = FontWeight.SemiBold, color = TextOnDark)
                                val directionLabel = if (lent) "You gave" else "You borrowed"
                                Text(directionLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                record.dueDate?.let {
                                    Text(
                                        "Due: ${SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(it))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                                if (record.isSettled) Text("Settled", color = Mint, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "₹${record.amount.toInt()}",
                                color = tint,
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (!record.isSettled) {
                                    TextButton(onClick = { viewModel.markSettled(record) }) {
                                        Text("Mark settled", color = Violet)
                                    }
                                }
                                IconButton(onClick = { viewModel.deleteLending(record) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete record",
                                        tint = Coral.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddLendingDialog(
            onDismiss = { showDialog = false },
            onSave = { name, amount, direction, note, dueDate ->
                viewModel.addLending(name, amount, direction, note, dueDate)
                showDialog = false
            }
        )
    }
}

@Composable
private fun AddLendingDialog(
    onDismiss: () -> Unit,
    onSave: (String, Double, LendingDirection, String, Long?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var direction by remember { mutableStateOf(LendingDirection.LENT) }
    var note by remember { mutableStateOf("") }
    var daysUntilDue by remember { mutableStateOf("7") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surface1,
        titleContentColor = TextOnDark,
        textContentColor = TextOnDark,
        title = { Text("New record") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row {
                    FilterChip(
                        selected = direction == LendingDirection.LENT,
                        onClick = { direction = LendingDirection.LENT },
                        label = { Text("I gave money") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Mint,
                            selectedLabelColor = AppBackground,
                            containerColor = Surface2,
                            labelColor = TextMuted
                        ),
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    FilterChip(
                        selected = direction == LendingDirection.BORROWED,
                        onClick = { direction = LendingDirection.BORROWED },
                        label = { Text("I borrowed money") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Coral,
                            selectedLabelColor = AppBackground,
                            containerColor = Surface2,
                            labelColor = TextMuted
                        )
                    )
                }
                OutlinedTextField(
                    value = name, onValueChange = { name = it }, label = { Text("Person's name", color = TextMuted) },
                    colors = darkFieldColorsLending(), shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = amount, onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Amount (₹)", color = TextMuted) },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = darkFieldColorsLending(), shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = daysUntilDue, onValueChange = { daysUntilDue = it.filter { c -> c.isDigit() } },
                    label = { Text("Remind me in (days)", color = TextMuted) },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = darkFieldColorsLending(), shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = note, onValueChange = { note = it }, label = { Text("Note (optional)", color = TextMuted) },
                    colors = darkFieldColorsLending(), shape = RoundedCornerShape(14.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amt = amount.toDoubleOrNull()
                val days = daysUntilDue.toIntOrNull() ?: 7
                if (name.isNotBlank() && amt != null && amt > 0) {
                    val dueDate = System.currentTimeMillis() + days * 24L * 60 * 60 * 1000
                    onSave(name, amt, direction, note, dueDate)
                }
            }) { Text("Save", color = Mint, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) } }
    )
}

@Composable
private fun darkFieldColorsLending() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Surface2,
    unfocusedContainerColor = Surface2,
    focusedTextColor = TextOnDark,
    unfocusedTextColor = TextOnDark,
    focusedBorderColor = Violet,
    unfocusedBorderColor = Surface2,
    focusedLabelColor = Violet,
    unfocusedLabelColor = TextMuted,
    cursorColor = Mint
)
