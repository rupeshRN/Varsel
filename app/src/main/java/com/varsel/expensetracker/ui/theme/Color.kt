package com.varsel.expensetracker.ui.theme

import androidx.compose.ui.graphics.Color

// ==============================================================================
// Fallback Material 3 Palette (Used for Android 11 & older or fixed branding)
// ==============================================================================

// Dark Theme Fallback Colors
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

// Light Theme Fallback Colors
val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// Accent: Emerald (Finance & Modern Growth)
val EmeraldPrimaryLight = Color(0xFF006A60)
val EmeraldOnPrimaryLight = Color(0xFFFFFFFF)
val EmeraldPrimaryContainerLight = Color(0xFF73F8E7)
val EmeraldOnPrimaryContainerLight = Color(0xFF00201C)
val EmeraldSecondaryLight = Color(0xFF4A635F)
val EmeraldSecondaryContainerLight = Color(0xFFCCE8E3)

val EmeraldPrimaryDark = Color(0xFF53DBCB)
val EmeraldOnPrimaryDark = Color(0xFF003731)
val EmeraldPrimaryContainerDark = Color(0xFF005048)
val EmeraldOnPrimaryContainerDark = Color(0xFF73F8E7)
val EmeraldSecondaryDark = Color(0xFFB1CCC7)
val EmeraldSecondaryContainerDark = Color(0xFF334B47)

// Accent: Ocean (Azure & Modern Fintech)
val OceanPrimaryLight = Color(0xFF006399)
val OceanOnPrimaryLight = Color(0xFFFFFFFF)
val OceanPrimaryContainerLight = Color(0xFFCEE5FF)
val OceanOnPrimaryContainerLight = Color(0xFF001D32)
val OceanSecondaryLight = Color(0xFF51606F)
val OceanSecondaryContainerLight = Color(0xFFD4E4F6)

val OceanPrimaryDark = Color(0xFF97CBFF)
val OceanOnPrimaryDark = Color(0xFF003353)
val OceanPrimaryContainerDark = Color(0xFF004B75)
val OceanOnPrimaryContainerDark = Color(0xFFCEE5FF)
val OceanSecondaryDark = Color(0xFFB9C8DA)
val OceanSecondaryContainerDark = Color(0xFF3A4857)

// Accent: Sunset Amber (Warm & Elegant)
val AmberPrimaryLight = Color(0xFF8B5000)
val AmberOnPrimaryLight = Color(0xFFFFFFFF)
val AmberPrimaryContainerLight = Color(0xFFFFDDB3)
val AmberOnPrimaryContainerLight = Color(0xFF2C1600)
val AmberSecondaryLight = Color(0xFF705B40)
val AmberSecondaryContainerLight = Color(0xFFFCDFA6)

val AmberPrimaryDark = Color(0xFFFFB85F)
val AmberOnPrimaryDark = Color(0xFF4A2800)
val AmberPrimaryContainerDark = Color(0xFF693C00)
val AmberOnPrimaryContainerDark = Color(0xFFFFDDB3)
val AmberSecondaryDark = Color(0xFFDFC38C)
val AmberSecondaryContainerDark = Color(0xFF57432B)

// Accent: Berry Rose (Vibrant & Distinctive)
val RosePrimaryLight = Color(0xFF9E2A4B)
val RoseOnPrimaryLight = Color(0xFFFFFFFF)
val RosePrimaryContainerLight = Color(0xFFFFD9DF)
val RoseOnPrimaryContainerLight = Color(0xFF3F0015)
val RoseSecondaryLight = Color(0xFF75565D)
val RoseSecondaryContainerLight = Color(0xFFFFD9DF)

val RosePrimaryDark = Color(0xFFFFB2BF)
val RoseOnPrimaryDark = Color(0xFF600025)
val RosePrimaryContainerDark = Color(0xFF7E1035)
val RoseOnPrimaryContainerDark = Color(0xFFFFD9DF)
val RoseSecondaryDark = Color(0xFFE5BDC5)
val RoseSecondaryContainerDark = Color(0xFF5B3F46)

// AMOLED True Black background
val AmoledBackground = Color(0xFF000000)
val AmoledSurface = Color(0xFF0A0A0A)

// ==============================================================================
// Custom Financial Status Colors (Consistent regardless of Material You state)
// ==============================================================================

/** High-contrast green indicator for positive income transactions */
val IncomeGreen = Color(0xFF10B981)
val IncomeGreenContainer = Color(0xFFD1FAE5)

// Semantic Income Role Tokens (light & dark / AMOLED safe)
val IncomeLight = Color(0xFF1B7A3B)
val OnIncomeLight = Color(0xFFFFFFFF)
val IncomeContainerLight = Color(0xFFC8E6C9)
val OnIncomeContainerLight = Color(0xFF0E3D1C)

val IncomeDark = Color(0xFF6EE7B7)
val OnIncomeDark = Color(0xFF003822)
val IncomeContainerDark = Color(0xFF0F4C2E)
val OnIncomeContainerDark = Color(0xFFA7F3D0)

/** High-contrast red indicator for expense transactions */
val ExpenseRed = Color(0xFFEF4444)
val ExpenseRedContainer = Color(0xFFFEE2E2)

/** Neutral status chip color for transfer/other types */
val NeutralBlue = Color(0xFF3B82F6)
