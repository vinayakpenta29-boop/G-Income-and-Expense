package com.example.expensetracker.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CrimsonDeep = Color(0xFF980F30)
val CrimsonAccent = Color(0xFFBE123C)
val RoseSoft = Color(0xFFFFF1F2)
val SlateCanvas = Color(0xFFF6F7F9)
val CardSurface = Color(0xFFFFFFFF)
val InkPrimary = Color(0xFF0F172A)
val InkSecondary = Color(0xFF64748B)
val IncomeGreen = Color(0xFF16A34A)
val IncomeBg = Color(0xFFDCFCE7)
val ExpenseRed = Color(0xFFDC2626)
val ExpenseBg = Color(0xFFFEE2E2)

private val PremiumLightColors = lightColorScheme(
    primary = CrimsonAccent,
    onPrimary = Color.White,
    primaryContainer = RoseSoft,
    onPrimaryContainer = CrimsonDeep,
    secondary = Color(0xFF334155),
    background = SlateCanvas,
    onBackground = InkPrimary,
    surface = CardSurface,
    onSurface = InkPrimary,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = InkSecondary,
    outline = Color(0xFFE2E8F0)
)

@Composable
fun ExpenseTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PremiumLightColors,
        content = content
    )
}
