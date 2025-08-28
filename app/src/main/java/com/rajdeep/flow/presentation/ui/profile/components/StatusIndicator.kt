package com.rajdeep.flow.presentation.ui.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun StatusIndicator(status: String) {
    val color = when (status.lowercase()) {
        "online" -> Color.Green
        "busy" -> Color.Red
        "offline" -> Color.Gray
        "invisible" -> Color.Gray
        else -> Color.Gray // Default to gray for unknown statuses
    }

    Box(
        modifier = Modifier
            .size(16.dp)
            .clip(CircleShape)
            .background(color)
            .border(2.dp, Color.White, CircleShape)
    )
}
