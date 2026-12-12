package com.moneycontrol.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.moneycontrol.app.data.DefaultCategories
import com.moneycontrol.app.data.TransactionType
import com.moneycontrol.app.ui.theme.*
import com.moneycontrol.app.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(viewModel: MainViewModel, onSaved: () -> Unit) {
    var amount by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(TransactionType.EXPENSE) }
    var category by remember { mutableStateOf(DefaultCategories.expense.first()) }
    var note by remember { mutableStateOf("") }
    var paymentMode by remember { mutableStateOf("Cash") }
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var paymentMenuExpanded by remember { mutableStateOf(false) }

    val categoryOptions = if (type == TransactionType.EXPENSE) DefaultCategories.expense else DefaultCategories.income
    val paymentOptions = listOf("Cash", "Bank", "UPI", "Card")

    Column(
        Modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Add transaction", style = MaterialTheme.typography.headlineMedium, color = TextOnDark)

        TypeToggle(
            selected = type,
            onSelected = {
                type = it
                category = if (type == TransactionType.EXPENSE) DefaultCategories.expense.first() else DefaultCategories.income.first()
            }
        )

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
            label = { Text("Amount (₹)", color = TextMuted) },
            placeholder = { Text("0", color = TextMuted) },
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors = darkFieldColors(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(expanded = categoryMenuExpanded, onExpandedChange = { categoryMenuExpanded = it }) {
            OutlinedTextField(
                value = category,
                onValueChange = {},
                readOnly = true,
                label = { Text("Category", color = TextMuted) },
                colors = darkFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = categoryMenuExpanded, onDismissRequest = { categoryMenuExpanded = false }) {
                categoryOptions.forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = {
                        category = option
                        categoryMenuExpanded = false
                    })
                }
            }
        }

        ExposedDropdownMenuBox(expanded = paymentMenuExpanded, onExpandedChange = { paymentMenuExpanded = it }) {
            OutlinedTextField(
                value = paymentMode,
                onValueChange = {},
                readOnly = true,
                label = { Text("Payment mode", color = TextMuted) },
                colors = darkFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = paymentMenuExpanded, onDismissRequest = { paymentMenuExpanded = false }) {
                paymentOptions.forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = {
                        paymentMode = option
                        paymentMenuExpanded = false
                    })
                }
            }
        }

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Note (optional)", color = TextMuted) },
            colors = darkFieldColors(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val amt = amount.toDoubleOrNull()
                if (amt != null && amt > 0) {
                    viewModel.addTransaction(amt, type, category, note, paymentMode)
                    onSaved()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = AppBackground),
            enabled = amount.toDoubleOrNull() != null
        ) {
            Text("Save transaction", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TypeToggle(selected: TransactionType, onSelected: (TransactionType) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Surface1, RoundedCornerShape(16.dp))
            .padding(4.dp)
    ) {
        ToggleOption("Expense", selected == TransactionType.EXPENSE, Coral, Modifier.weight(1f)) {
            onSelected(TransactionType.EXPENSE)
        }
        ToggleOption("Income", selected == TransactionType.INCOME, Mint, Modifier.weight(1f)) {
            onSelected(TransactionType.INCOME)
        }
    }
}

@Composable
private fun ToggleOption(label: String, selected: Boolean, activeColor: androidx.compose.ui.graphics.Color, modifier: Modifier, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier
            .background(
                if (selected) activeColor else androidx.compose.ui.graphics.Color.Transparent,
                RoundedCornerShape(12.dp)
            )
            .padding(vertical = 10.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (selected) AppBackground else TextMuted,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyMedium
        )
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
