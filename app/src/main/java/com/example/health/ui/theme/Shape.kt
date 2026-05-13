package com.example.health.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

val CardShape = RoundedCornerShape(20.dp)
val ChipShape = RoundedCornerShape(12.dp)
val BottomSheetShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
val SOSButtonShape = RoundedCornerShape(24.dp) // Changed from Circle to Squircle-like
val BannerShape = RoundedCornerShape(16.dp)
