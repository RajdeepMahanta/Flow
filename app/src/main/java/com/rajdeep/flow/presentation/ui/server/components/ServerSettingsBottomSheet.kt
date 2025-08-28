package com.rajdeep.flow.presentation.ui.server.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerSettingsBottomSheet(
    onDismiss: () -> Unit,
    sheetState: SheetState,
    serverName: String,
    isOwner: Boolean = false,
    onAddChannel: () -> Unit,
    onDeleteChannel: () -> Unit,
    onRenameServer: () -> Unit,
    onRenameChannel: () -> Unit,
    onChangeServerIcon: () -> Unit,
    onDeleteServer: () -> Unit,
    onKickMember: () -> Unit = {}
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Title
            Text(
                text = "Server Settings - $serverName",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Channel Management Section
            Text(
                text = "Channel Management",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Add Channel
            SettingsOption(
                icon = Icons.Default.Add,
                title = "Add Channel",
                description = "Create a new channel",
                onClick = onAddChannel
            )

            // Rename Channel
            SettingsOption(
                icon = Icons.Default.Edit,
                title = "Rename Channel",
                description = "Change channel name",
                onClick = onRenameChannel
            )

            // Delete Channel
            SettingsOption(
                icon = Icons.Default.Delete,
                title = "Delete Channel",
                description = "Remove an existing channel",
                onClick = onDeleteChannel,
                isDestructive = true
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            // Member Management Section (Only for owners)
            if (isOwner) {
                Text(
                    text = "Member Management",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Kick Member
                SettingsOption(
                    icon = Icons.Default.PersonRemove,
                    title = "Kick Member",
                    description = "Remove a member from the server",
                    onClick = onKickMember,
                    isDestructive = true
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
            }

            // Server Management Section
            Text(
                text = "Server Management",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Rename Server
            SettingsOption(
                icon = Icons.Default.Edit,
                title = "Rename Server",
                description = "Change server name",
                onClick = onRenameServer
            )

            // Change Server Icon
            SettingsOption(
                icon = Icons.Default.Image,
                title = "Change Server Icon",
                description = "Update server icon",
                onClick = onChangeServerIcon
            )

            // Delete Server
            SettingsOption(
                icon = Icons.Default.Delete,
                title = "Delete Server",
                description = "Permanently delete this server",
                onClick = onDeleteServer,
                isDestructive = true
            )

            // Bottom spacing
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(24.dp),
                tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
