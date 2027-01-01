package com.example.expensetracker.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.expensetracker.data.TransactionEntity
import com.example.expensetracker.data.TransactionType

private val quickCategories = listOf(
    "Salary", "PF / Savings", "Food", "Travel", "Bills", "Shopping", "Health", "Other"
)
private val accounts = listOf("UPI", "Cash", "Bank", "Card")
private val TransferAccent = Color(0xFF0369A1)
private val TransferSoft = Color(0xFFE0F2FE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
    initial: TransactionEntity? = null,
    onDismiss: () -> Unit,
    onSave: (TransactionEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var type by remember { mutableStateOf(initial?.type ?: TransactionType.EXPENSE) }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var amountText by remember {
        mutableStateOf(
            initial?.amount?.let { amt ->
                if (amt % 1.0 == 0.0) amt.toLong().toString() else amt.toString()
            } ?: ""
        )
    }
    var category by remember { mutableStateOf(initial?.category ?: "Food") }
    var payment by remember { mutableStateOf(initial?.paymentMethod ?: "UPI") }
    var toAccount by remember { mutableStateOf(initial?.toAccount ?: "Cash") }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateCanvas,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (initial == null) "Add Transaction" else "Edit Transaction",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    Text(
                        text = when (type) {
                            TransactionType.EXPENSE -> "Record money going out"
                            TransactionType.INCOME -> "Record money coming in"
                            TransactionType.TRANSFER -> "Move money between accounts"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
            }

            // Segmented Type Switcher
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TypeSegmentButton(
                        label = "Expense",
                        icon = Icons.Default.TrendingDown,
                        selected = type == TransactionType.EXPENSE,
                        activeColor = ExpenseRed,
                        activeBg = ExpenseBg,
                        onClick = { type = TransactionType.EXPENSE },
                        modifier = Modifier.weight(1f)
                    )
                    TypeSegmentButton(
                        label = "Income",
                        icon = Icons.Default.TrendingUp,
                        selected = type == TransactionType.INCOME,
                        activeColor = IncomeGreen,
                        activeBg = IncomeBg,
                        onClick = { type = TransactionType.INCOME },
                        modifier = Modifier.weight(1f)
                    )
                    TypeSegmentButton(
                        label = "Transfer",
                        icon = Icons.Default.SwapHoriz,
                        selected = type == TransactionType.TRANSFER,
                        activeColor = TransferAccent,
                        activeBg = TransferSoft,
                        onClick = {
                            type = TransactionType.TRANSFER
                            if (title.isBlank()) title = "UPI to Cash"
                            category = "Transfer"
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Hero Amount Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "AMOUNT",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "₹",
                            style = MaterialTheme.typography.headlineMedium,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = when (type) {
                                TransactionType.EXPENSE -> ExpenseRed
                                TransactionType.INCOME -> IncomeGreen
                                TransactionType.TRANSFER -> TransferAccent
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = {
                                amountText = it
                                errorText = null
                            },
                            placeholder = {
                                Text(
                                    "0.00",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontFamily = FontFamily.Monospace,
                                    color = InkSecondary.copy(alpha = 0.5f)
                                )
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Quick Transfer Presets
            if (type == TransactionType.TRANSFER) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    PresetPill("Cash → Bank") {
                        payment = "Cash"
                        toAccount = "Bank"
                        title = "Cash Deposit"
                    }
                    PresetPill("Bank → Cash") {
                        payment = "Bank"
                        toAccount = "Cash"
                        title = "ATM Withdrawal"
                    }
                    PresetPill("UPI → Cash") {
                        payment = "UPI"
                        toAccount = "Cash"
                        title = "UPI to Cash"
                    }
                }
            }

            // Form Fields Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SheetField(
                        value = title,
                        onValueChange = {
                            title = it
                            errorText = null
                        },
                        label = "Title",
                        placeholder = "e.g., Salary, Grocery, ATM"
                    )

                    if (type == TransactionType.TRANSFER) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SheetField(
                                value = payment,
                                onValueChange = { payment = it },
                                label = "From Account",
                                placeholder = "UPI / Bank / Cash",
                                modifier = Modifier.weight(1f)
                            )
                            SheetField(
                                value = toAccount,
                                onValueChange = { toAccount = it },
                                label = "To Account",
                                placeholder = "Cash / Bank",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Category",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                quickCategories.forEach { cat ->
                                    val active = category.equals(cat, ignoreCase = true)
                                    SelectablePill(
                                        text = cat,
                                        selected = active,
                                        onClick = { category = cat }
                                    )
                                }
                            }
                            SheetField(
                                value = category,
                                onValueChange = { category = it },
                                label = "Custom Category",
                                placeholder = "Category name"
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Account",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                accounts.forEach { acc ->
                                    val active = payment.equals(acc, ignoreCase = true)
                                    SelectablePill(
                                        text = acc,
                                        selected = active,
                                        onClick = { payment = acc }
                                    )
                                }
                            }
                        }
                    }

                    SheetField(
                        value = note,
                        onValueChange = { note = it },
                        label = "Note (optional)",
                        placeholder = "Add reference or details",
                        singleLine = false
                    )
                }
            }

            if (errorText != null) {
                Text(
                    text = errorText!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = ExpenseRed,
                    fontWeight = FontWeight.Medium
                )
            }

            // Action Buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel", color = InkPrimary, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = {
                        val amount = amountText.trim().toDoubleOrNull()
                        if (title.isBlank()) {
                            errorText = "Please enter a title."
                            return@Button
                        }
                        if (amount == null || amount <= 0.0) {
                            errorText = "Please enter a valid amount greater than 0."
                            return@Button
                        }
                        onSave(
                            TransactionEntity(
                                id = initial?.id ?: 0L,
                                title = title.trim(),
                                amount = amount,
                                type = type,
                                category = if (type == TransactionType.TRANSFER) {
                                    "Transfer"
                                } else {
                                    category.ifBlank { "Other" }.trim()
                                },
                                paymentMethod = payment.ifBlank { "UPI" }.trim(),
                                toAccount = if (type == TransactionType.TRANSFER) {
                                    toAccount.ifBlank { "Cash" }.trim()
                                } else {
                                    ""
                                },
                                note = note.trim(),
                                timestampMillis = initial?.timestampMillis ?: System.currentTimeMillis()
                            )
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonAccent,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier.weight(1.4f)
                ) {
                    Text(
                        text = if (initial == null) "Save Transaction" else "Update",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun TypeSegmentButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    activeColor: Color,
    activeBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) activeBg else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) activeColor else InkSecondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) activeColor else InkSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SelectablePill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) CrimsonDeep else SlateCanvas,
        border = BorderStroke(1.dp, if (selected) CrimsonDeep else Color(0xFFE2E8F0)),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) Color.White else InkPrimary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun PresetPill(
    text: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = TransferSoft,
        border = BorderStroke(1.dp, TransferAccent.copy(alpha = 0.25f)),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = TransferAccent,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun SheetField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    singleLine: Boolean = true,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder, color = InkSecondary.copy(alpha = 0.6f)) },
        singleLine = singleLine,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = SlateCanvas,
            unfocusedContainerColor = SlateCanvas,
            focusedBorderColor = CrimsonAccent,
            unfocusedBorderColor = Color(0xFFE2E8F0)
        ),
        modifier = modifier.fillMaxWidth()
    )
}
