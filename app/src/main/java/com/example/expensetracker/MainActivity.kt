package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.expensetracker.ui.ExpenseScreen
import com.example.expensetracker.ui.ExpenseTrackerTheme
import com.example.expensetracker.ui.ExpenseViewModel
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExpenseTrackerTheme {
                val vm: ExpenseViewModel = viewModel()
                ExpenseScreen(vm)
            }
        }
    }
}
