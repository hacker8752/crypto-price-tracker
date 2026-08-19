package com.cryptopulse.app.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Consistent corner radius system for CryptoPulse.
 * Uses a 12dp default radius for cards and 16dp for bottom sheets/dialogs
 * to achieve a modern, slightly rounded aesthetic.
 */
val CryptoPulseShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)
