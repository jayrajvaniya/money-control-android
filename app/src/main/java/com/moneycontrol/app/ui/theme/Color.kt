package com.moneycontrol.app.ui.theme

import androidx.compose.ui.graphics.Color

// Modern dark fintech palette
val AppBackground = Color(0xFF14151A)   // charcoal page background
val Surface1 = Color(0xFF1C1D24)        // elevated card surface
val Surface2 = Color(0xFF25262F)        // track / secondary surface (progress bg, chips)

val Mint = Color(0xFF00E5A0)            // primary accent / income
val Coral = Color(0xFFFF5C72)           // expense
val Violet = Color(0xFF7C5CFC)          // secondary accent (targets, FABs)
val Amber = Color(0xFFFFC24B)
val SkyBlue = Color(0xFF4BC7FF)

val TextOnDark = Color(0xFFF5F5F7)
val TextMuted = Color(0xFF8B8C97)

// Kept for any legacy references; now mapped onto the dark palette
val Primary = Violet
val PrimaryDark = Color(0xFF5B3FE0)
val IncomeGreen = Mint
val ExpenseRed = Coral
val BackgroundLight = AppBackground
val SurfaceLight = Surface1
val TextPrimary = TextOnDark
val TextSecondary = TextMuted

val ChartColors = listOf(
    Mint, Violet, Coral, Amber, SkyBlue,
    Color(0xFFB98BFF), Color(0xFF37D6C4), Color(0xFFFF8A65), Color(0xFF6EE7B7), Color(0xFF9CA3AF)
)
