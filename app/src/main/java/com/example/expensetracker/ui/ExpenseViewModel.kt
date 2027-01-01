package com.example.expensetracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.AppDatabase
import com.example.expensetracker.data.TransactionEntity
import com.example.expensetracker.data.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class FilterMode { ALL, INCOME, EXPENSE, TRANSFER }

data class ExpenseUiState(
    val transactions: List<TransactionEntity> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0,
    val cashBalance: Double = 0.0,
    val bankBalance: Double = 0.0,
    val monthlyBudget: Double = 25000.0,
    val filterMode: FilterMode = FilterMode.ALL,
    val searchQuery: String = ""
)

class ExpenseViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.getInstance(app).transactionDao()

    private val filterMode = MutableStateFlow(FilterMode.ALL)
    private val searchQuery = MutableStateFlow("")
    private val monthlyBudget = MutableStateFlow(25000.0)

    val uiState: StateFlow<ExpenseUiState> = combine(
        dao.observeAll(),
        filterMode,
        searchQuery,
        monthlyBudget
    ) { all, mode, query, budget ->
        val income = all.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val expense = all.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }

        var cash = 0.0
        var bank = 0.0

        all.forEach { t ->
            val fromIsCash = t.paymentMethod.equals("Cash", ignoreCase = true)
            val toIsCash = t.toAccount.equals("Cash", ignoreCase = true)

            when (t.type) {
                TransactionType.INCOME -> if (fromIsCash) cash += t.amount else bank += t.amount
                TransactionType.EXPENSE -> if (fromIsCash) cash -= t.amount else bank -= t.amount
                TransactionType.TRANSFER -> {
                    if (fromIsCash) cash -= t.amount else bank -= t.amount
                    if (toIsCash) cash += t.amount else bank += t.amount
                }
            }
        }

        val filtered = all.filter { item ->
            val matchesType = when (mode) {
                FilterMode.ALL -> true
                FilterMode.INCOME -> item.type == TransactionType.INCOME
                FilterMode.EXPENSE -> item.type == TransactionType.EXPENSE
                FilterMode.TRANSFER -> item.type == TransactionType.TRANSFER
            }
            val matchesQuery = query.isBlank() ||
                item.title.contains(query, ignoreCase = true) ||
                item.category.contains(query, ignoreCase = true) ||
                item.note.contains(query, ignoreCase = true) ||
                item.paymentMethod.contains(query, ignoreCase = true) ||
                item.toAccount.contains(query, ignoreCase = true)
            matchesType && matchesQuery
        }

        ExpenseUiState(
            transactions = filtered,
            totalIncome = income,
            totalExpense = expense,
            balance = income - expense,
            cashBalance = cash,
            bankBalance = bank,
            monthlyBudget = budget,
            filterMode = mode,
            searchQuery = query
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExpenseUiState())

    fun setFilter(mode: FilterMode) { filterMode.value = mode }
    fun setSearch(query: String) { searchQuery.value = query }
    fun setMonthlyBudget(budget: Double) { if (budget > 0) monthlyBudget.value = budget }

    fun addOrUpdate(item: TransactionEntity) = viewModelScope.launch {
        if (item.id == 0L) dao.insert(item) else dao.update(item)
    }

    fun delete(item: TransactionEntity) = viewModelScope.launch { dao.delete(item) }
    fun clearAll() = viewModelScope.launch { dao.deleteAll() }
}
