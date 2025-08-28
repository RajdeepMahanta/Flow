package com.rajdeep.flow.presentation.ui.chat.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * A component that displays a "user is typing..." indicator.
 *
 * @param typingUsers A list of usernames who are currently typing.
 */
@Composable
fun TypingIndicator(
    typingUsers: List<String>
) {
    if (typingUsers.isEmpty()) {
        return
    }

    val text = when (typingUsers.size) {
        1 -> "${typingUsers.first()} is typing..."
        2 -> "${typingUsers.joinToString(" and ")} are typing..."
        else -> "Several people are typing..."
    }

    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // You could add a pulsing dot animation here for more visual flair
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
