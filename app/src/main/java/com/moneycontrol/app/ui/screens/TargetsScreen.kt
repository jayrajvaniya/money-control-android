package com.moneycontrol.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneycontrol.app.data.DefaultCategories
import com.moneycontrol.app.data.TargetPeriod
import com.moneycontrol.app.ui.components.TargetProgressBar
import com.moneycontrol.app.ui.theme.*
import com.moneycontrol.app.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TargetsScreen(viewModel: MainViewModel) {
    val targets by viewModel.activeTargets.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = AppBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = Violet,
                contentColor = androidx.compose.ui.graphics.Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add target")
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
            item { Text("Targets", style = MaterialTheme.typography.headlineMedium, color = TextOnDark) }

            if (targets.isEmpty()) {
                item { Text("No targets yet. Tap + to set a weekly or monthly spending limit.", color = TextMuted) }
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
                            Column {
                                Text(target.name, fontWeight = FontWeight.SemiBold, color = TextOnDark)
                                Text("${target.category} • ${target.period.name.lowercase()}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                            IconButton(onClick = { viewModel.deleteTarget(target) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Coral)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        TargetProgressBar(progress = (spend / target.limitAmount).toFloat())
                        Spacer(Modifier.height(6.dp))
                        Text("₹${spend.toInt()} of ₹${target.limitAmount.toInt()} used", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddTargetDialog(
            onDismiss = { showDialog = false },
            onSave = { name, category, limit, period ->
                viewModel.addTarget(name, category, limit, period)
                showDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTargetDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Double, TargetPeriod) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }
    var limit by remember { mutableStateOf("") }
    var period by remember { mutableStateOf(TargetPeriod.WEEKLY) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var periodExpanded by remember { mutableStateOf(false) }
    val categoryOptions = listOf("All") + DefaultCategories.expense

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surface1,
        titleContentColor = TextOnDark,
        textContentColor = TextOnDark,
        title = { Text("New target") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it }, label = { Text("Target name", color = TextMuted) },
                    colors = darkDialogFieldColors(), shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = limit, onValueChange = { limit = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Limit (₹)", color = TextMuted) },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = darkDialogFieldColors(), shape = RoundedCornerShape(14.dp)
                )
                ExposedDropdownMenuBox(expanded = categoryExpanded, onExpandedChange = { categoryExpanded = it }) {
                    OutlinedTextField(
                        value = category, onValueChange = {}, readOnly = true, label = { Text("Category", color = TextMuted) },
                        colors = darkDialogFieldColors(), shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                        categoryOptions.forEach { opt ->
                            DropdownMenuItem(text = { Text(opt) }, onClick = { category = opt; categoryExpanded = false })
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = periodExpanded, onExpandedChange = { periodExpanded = it }) {
                    OutlinedTextField(
                        value = period.name.lowercase().replaceFirstChar { it.uppercase() },
                        onValueChange = {}, readOnly = true, label = { Text("Period", color = TextMuted) },
                        colors = darkDialogFieldColors(), shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = periodExpanded, onDismissRequest = { periodExpanded = false }) {
                        listOf(TargetPeriod.DAILY, TargetPeriod.WEEKLY, TargetPeriod.MONTHLY).forEach { p ->
                            DropdownMenuItem(text = { Text(p.name.lowercase().replaceFirstChar { it.uppercase() }) }, onClick = {
                                period = p; periodExpanded = false
                            })
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amt = limit.toDoubleOrNull()
                    if (name.isNotBlank() && amt != null && amt > 0) {
                        onSave(name, category, amt, period)
                    }
                }
            ) { Text("Save", color = Mint, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) } }
    )
}

@Composable
private fun darkDialogFieldColors() = OutlinedTextFieldDefaults.colors(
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
