package com.example.expensetracker.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val IncomeGreen = Color(0xFF15803D)
val ExpenseRed = Color(0xFFB91C1C)
val BrandPrimary = Color(0xFF0F766E)

private val LightColors = lightColorScheme(
    primary = BrandPrimary,
    secondary = Color(0xFF334155),
    background = Color(0xFFF8FAFC),
    surface = Color.White
)

@Composable
fun ExpenseTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
