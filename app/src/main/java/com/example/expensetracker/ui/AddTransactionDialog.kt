package com.example.expensetracker.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.expensetracker.data.TransactionEntity
import com.example.expensetracker.data.TransactionType

private val paymentMethods = listOf("UPI", "Cash", "Bank", "Card")

@Composable
fun AddTransactionDialog(
    initial: TransactionEntity? = null,
    onDismiss: () -> Unit,
    onSave: (TransactionEntity) -> Unit
) {
    var type by remember { mutableStateOf(initial?.type ?: TransactionType.EXPENSE) }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var amountText by remember { mutableStateOf(initial?.amount?.toString() ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Food") }
    var payment by remember { mutableStateOf(initial?.paymentMethod ?: "UPI") }
    var toAccount by remember { mutableStateOf(initial?.toAccount ?: "Cash") }
    var note by remember { mutableStateOf(initial?.note ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                when {
                    initial != null -> "Edit Transaction"
                    type == TransactionType.TRANSFER -> "Self Transfer"
                    else -> "Add Transaction"
                }
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    FilterChip(
                        selected = type == TransactionType.EXPENSE,
                        onClick = { type = TransactionType.EXPENSE },
                        label = { Text("Expense") }
                    )
                    FilterChip(
                        selected = type == TransactionType.INCOME,
                        onClick = { type = TransactionType.INCOME },
                        label = { Text("Income") }
                    )
                    FilterChip(
                        selected = type == TransactionType.TRANSFER,
                        onClick = {
                            type = TransactionType.TRANSFER
                            if (title.isBlank()) title = "UPI to Cash"
                            category = "Transfer"
                        },
                        label = { Text("Transfer") }
                    )
                }

                if (type == TransactionType.TRANSFER) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        AssistChip(
                            onClick = {
                                payment = "Cash"
                                toAccount = "Bank"
                                title = "Cash Deposit"
                            },
                            label = { Text("Cash → Bank") }
                        )
                        AssistChip(
                            onClick = {
                                payment = "Bank"
                                toAccount = "Cash"
                                title = "ATM Withdrawal"
                            },
                            label = { Text("Bank → Cash") }
                        )
                        AssistChip(
                            onClick = {
                                payment = "UPI"
                                toAccount = "Cash"
                                title = "UPI to Cash"
                            },
                            label = { Text("UPI → Cash") }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                if (type == TransactionType.TRANSFER) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = payment,
                            onValueChange = { payment = it },
                            label = { Text("From") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = toAccount,
                            onValueChange = { toAccount = it },
                            label = { Text("To") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = payment,
                        onValueChange = { payment = it },
                        label = { Text("Account (${paymentMethods.joinToString(", ")})") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amount = amountText.toDoubleOrNull() ?: return@TextButton
                if (title.isBlank() || amount <= 0.0) return@TextButton
                onSave(
                    TransactionEntity(
                        id = initial?.id ?: 0L,
                        title = title.trim(),
                        amount = amount,
                        type = type,
                        category = if (type == TransactionType.TRANSFER) "Transfer" else category.ifBlank { "Other" }.trim(),
                        paymentMethod = payment.ifBlank { "UPI" }.trim(),
                        toAccount = if (type == TransactionType.TRANSFER) toAccount.ifBlank { "Cash" }.trim() else "",
                        note = note.trim(),
                        timestampMillis = initial?.timestampMillis ?: System.currentTimeMillis()
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
