package com.example.expensetracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType {
    INCOME, EXPENSE, TRANSFER
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val category: String,
    val paymentMethod: String,       // For TRANSFER: acts as "From Account" (e.g., Bank, UPI, Cash)
    val toAccount: String = "",      // For TRANSFER: acts as "To Account" (e.g., Cash, Bank)
    val note: String = "",
    val timestampMillis: Long = System.currentTimeMillis()
)
