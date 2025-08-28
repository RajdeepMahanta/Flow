package com.rajdeep.flow.presentation.ui.chat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.rajdeep.flow.domain.model.Reaction

/**
 * A component that displays the reactions on a message.
 *
 * @param reactions The list of reactions to display.
 * @param onReactionClicked The lambda to be executed when a reaction is clicked.
 */
@Composable
fun ReactionBar(
    reactions: List<Reaction>,
    onReactionClicked: (String) -> Unit
) {
    LazyRow(
        modifier = Modifier.padding(top = 4.dp)
    ) {
        items(reactions) { reaction ->
            ReactionPill(
                reaction = reaction,
                onClick = { onReactionClicked(reaction.emoji) }
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
    }
}

/**
 * A single reaction "pill" showing an emoji and its count.
 */
@Composable
private fun ReactionPill(
    reaction: Reaction,
    onClick: () -> Unit
) {
    // TODO: Add logic to check if the current user has reacted to highlight the pill
    val hasCurrentUserReacted = false
    val backgroundColor = if (hasCurrentUserReacted) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
    }
    val borderColor = if (hasCurrentUserReacted) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = reaction.emoji)
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = reaction.count.toString(),
            style = MaterialTheme.typography.labelMedium
        )
    }
}
