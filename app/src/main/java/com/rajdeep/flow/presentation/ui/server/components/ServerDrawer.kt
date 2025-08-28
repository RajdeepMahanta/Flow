package com.rajdeep.flow.presentation.ui.server.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.rajdeep.flow.domain.model.Server

/**
 * A drawer or menu component for displaying server-specific actions.
 *
 * @param server The server for which to show options.
 * @param onInviteClicked Lambda for when "Invite People" is clicked.
 * @param onSettingsClicked Lambda for when "Server Settings" is clicked.
 * @param onCreateChannelClicked Lambda for when "Create Channel" is clicked.
 */
@Composable
fun ServerDrawer(
    server: Server,
    onInviteClicked: () -> Unit,
    onSettingsClicked: () -> Unit,
    onCreateChannelClicked: () -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        DrawerItem(
            icon = Icons.Default.Email,
            text = "Invite People",
            onClick = onInviteClicked
        )
        DrawerItem(
            icon = Icons.Default.Settings,
            text = "Server Settings",
            onClick = onSettingsClicked
        )
        DrawerItem(
            icon = Icons.Default.Notifications,
            text = "Notification Settings",
            onClick = { /* TODO */ }
        )
        Divider(modifier = Modifier.padding(vertical = 8.dp))
        DrawerItem(
            icon = Icons.Default.Add,
            text = "Create Channel",
            onClick = onCreateChannelClicked
        )
        // ... other items like "Create Category", "Create Event"
    }
}

@Composable
private fun DrawerItem(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(text)
    }
}
