package com.rajdeep.flow.presentation.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val Shapes = Shapes(
    // Small components like buttons, chips, text fields
    small = RoundedCornerShape(8.dp),

    // Medium components like cards
    medium = RoundedCornerShape(12.dp),

    // Large components like bottom sheets, dialogs
    large = RoundedCornerShape(16.dp)
)
