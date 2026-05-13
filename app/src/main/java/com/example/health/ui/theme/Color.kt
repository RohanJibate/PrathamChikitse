package com.example.health.ui.theme

import androidx.compose.ui.graphics.Color

// === New Modern Palette (Indigo & Slate) ===
val PrimaryBlue = Color(0xFF4F46E5) // Indigo 600
val PrimaryBlueLight = Color(0xFF818CF8)
val PrimaryBlueDark = Color(0xFF3730A3)
val PrimaryBlueContainer = Color(0xFFE0E7FF)
val PrimaryBlueContainerDark = Color(0xFF1E1B4B)

val SecondarySlate = Color(0xFF475569) // Slate 600
val SecondarySlateLight = Color(0xFF94A3B8)
val SecondarySlateDark = Color(0xFF1E293B)

// === Emergency Semantic Colors ===
val EmergencyRed = Color(0xFFDC2626) // Red 600
val EmergencyRedLight = Color(0xFFF87171)
val EmergencyRedDark = Color(0xFF7F1D1D)
val EmergencyRedContainer = Color(0xFFFEE2E2)
val EmergencyRedContainerDark = Color(0xFF450A0A)

// === Warning ===
val WarningAmber = Color(0xFFD97706) // Amber 600
val WarningAmberLight = Color(0xFFFBBF24)
val WarningAmberContainer = Color(0xFFFEF3C7)
val WarningAmberContainerDark = Color(0xFF451A03)

// === Safe / Success ===
val SafeGreen = Color(0xFF059669) // Emerald 600
val SafeGreenLight = Color(0xFF34D399)
val SafeGreenContainer = Color(0xFFD1FAE5)
val SafeGreenContainerDark = Color(0xFF064E3B)

// === Severity Indicators ===
val SeverityCritical = Color(0xFFDC2626)
val SeverityHigh = Color(0xFFEA580C)
val SeverityMedium = Color(0xFFD97706)
val SeverityLow = Color(0xFF059669)

// === Neutral Surfaces (Light) ===
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceContainerLight = Color(0xFFF1F5F9)
val SurfaceContainerHighLight = Color(0xFFE2E8F0)
val OnSurfaceLight = Color(0xFF0F172A)
val OnSurfaceVariantLight = Color(0xFF475569)

// === Neutral Surfaces (Dark) ===
val SurfaceDark = Color(0xFF020617)
val SurfaceContainerDark = Color(0xFF0F172A)
val SurfaceContainerHighDark = Color(0xFF1E293B)
val OnSurfaceDark = Color(0xFFF1F5F9)
val OnSurfaceVariantDark = Color(0xFF94A3B8)

// === Background ===
val BackgroundLight = Color(0xFFF8FAFC)
val BackgroundDark = Color(0xFF020617)

// === Outline ===
val OutlineLight = Color(0xFFCBD5E1)
val OutlineDark = Color(0xFF334155)

// Aliases for compatibility if needed, but we should update Theme.kt
val MedicalTeal = PrimaryBlue
val MedicalTealLight = PrimaryBlueLight
val DeepBlue = SecondarySlate
val MedicalTealDark = PrimaryBlueDark
val MedicalTealContainer = PrimaryBlueContainer
val MedicalTealContainerDark = PrimaryBlueContainerDark
val DeepBlueLight = SecondarySlateLight
val DeepBlueDark = SecondarySlateDark
