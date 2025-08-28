package com.rajdeep.flow.presentation.ui.server

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rajdeep.flow.domain.usecase.auth.GetCurrentUserUseCase
import com.rajdeep.flow.presentation.ui.server.components.AddChannelDialog
import com.rajdeep.flow.presentation.ui.server.components.DeleteChannelDialog
import com.rajdeep.flow.presentation.ui.server.components.KickMemberDialog
import com.rajdeep.flow.presentation.ui.server.components.MemberList
import com.rajdeep.flow.presentation.ui.server.components.ServerSettingsBottomSheet
import com.rajdeep.flow.presentation.ui.server.components.RenameChannelDialog
import com.rajdeep.flow.presentation.ui.server.components.RenameServerDialog
import com.rajdeep.flow.presentation.ui.server.components.ChangeServerIconDialog
import com.rajdeep.flow.presentation.ui.server.components.DeleteServerDialog
import com.rajdeep.flow.presentation.ui.server.components.LeaveServerDialog
import com.rajdeep.flow.presentation.viewmodel.ServerScreenState
import com.rajdeep.flow.presentation.viewmodel.ServerSettingsViewModel
import com.rajdeep.flow.presentation.viewmodel.ServerViewModel
import com.rajdeep.flow.presentation.viewmodel.MemberViewModel
import kotlinx.coroutines.flow.firstOrNull

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerMembersScreen(
    serverId: String,
    onBackClick: () -> Unit,
    serverViewModel: ServerViewModel = hiltViewModel(),
    settingsViewModel: ServerSettingsViewModel = hiltViewModel(),
    getCurrentUserUseCase: GetCurrentUserUseCase = hiltViewModel<ServerViewModel>().getCurrentUserUseCase
) {
    val serverState by serverViewModel.serverState.collectAsState()
    var currentUserId by remember { mutableStateOf<String?>(null) }
    val bottomSheetState = rememberModalBottomSheetState()
    val settingsState by settingsViewModel.uiState.collectAsState()
    val settingsEvent by settingsViewModel.oneTimeEvent.collectAsState()
    var showBottomSheet by remember { mutableStateOf(false) }
    var showKickMemberDialog by remember { mutableStateOf(false) }

    // Get current user ID
    LaunchedEffect(Unit) {
        val currentUser = getCurrentUserUseCase().firstOrNull()
        currentUserId = currentUser?.uid
    }

    // Handle server deletion and leave events - navigate back when server is deleted/left
    LaunchedEffect(settingsEvent) {
        settingsEvent?.let { event ->
            when (event) {
                is com.rajdeep.flow.presentation.viewmodel.ServerSettingsEvent.ServerDeleted -> {
                    android.util.Log.d("ServerMembersScreen", "Server deleted event received - navigating to main screen")
                    // Add small delay to ensure dialog dismisses properly before navigation
                    kotlinx.coroutines.delay(100)
                    // Refresh server list and navigate back to main screen
                    serverViewModel.refreshServers()
                    onBackClick()
                }
                is com.rajdeep.flow.presentation.viewmodel.ServerSettingsEvent.ServerLeft -> {
                    android.util.Log.d("ServerMembersScreen", "Server left event received - handling dialog dismissal and navigation")
                    // Dismiss dialog and navigate immediately
                    settingsViewModel.hideLeaveServerDialog()
                    // Refresh server list and navigate back to main screen immediately
                    serverViewModel.refreshServers()
                    onBackClick()
                }
            }
            settingsViewModel.consumeOneTimeEvent()
        }
    }

    // Find the current server based on serverId
    val currentServer = when (val state = serverState) {
        is ServerScreenState.Success -> {
            state.servers.find { it.serverId == serverId }
        }
        else -> null
    }

    // Check if current user is the server owner
    val isOwner = currentUserId != null && currentServer?.ownerId == currentUserId

    // Get enriched server members with complete user details for kick member dialog
    val serverMembers by serverViewModel.getEnrichedServerMembers(serverId).collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currentServer?.name ?: "Server Members",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.weight(1f))

                        // Show "Settings" for owners, "Leave" for non-owners
                        if (isOwner) {
                            Text(
                                text = "Settings",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clickable {
                                        settingsViewModel.loadChannels(serverId)
                                        showBottomSheet = true
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        } else {
                            Text(
                                text = "Leave",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .clickable {
                                        settingsViewModel.showLeaveServerDialog()
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            currentServer?.let { server ->
                MemberList(
                    server = server,
                    modifier = Modifier.fillMaxSize()
                )
            } ?: run {
                // Show loading or error state
                Text(
                    text = "Server not found",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Show bottom sheet when requested (only for owners)
        if (showBottomSheet && currentServer != null && isOwner) {
            ServerSettingsBottomSheet(
                onDismiss = { showBottomSheet = false },
                sheetState = bottomSheetState,
                serverName = currentServer.name,
                isOwner = isOwner,
                onAddChannel = {
                    settingsViewModel.showAddChannelDialog()
                    showBottomSheet = false
                },
                onDeleteChannel = {
                    settingsViewModel.showDeleteChannelDialog()
                    showBottomSheet = false
                },
                onRenameServer = {
                    settingsViewModel.showRenameServerDialog()
                    showBottomSheet = false
                },
                onRenameChannel = {
                    settingsViewModel.showRenameChannelDialog()
                    showBottomSheet = false
                },
                onChangeServerIcon = {
                    settingsViewModel.showChangeServerIconDialog()
                    showBottomSheet = false
                },
                onDeleteServer = {
                    settingsViewModel.showDeleteServerDialog()
                    showBottomSheet = false
                },
                onKickMember = {
                    showKickMemberDialog = true
                    showBottomSheet = false
                }
            )
        }

        // Show leave server dialog when requested (only for non-owners)
        if (settingsState.isLeaveServerDialogVisible && currentServer != null) {
            val userId = currentUserId // Store in local variable to enable smart cast
            if (userId != null) {
                LeaveServerDialog(
                    serverName = currentServer.name,
                    onDismiss = { settingsViewModel.hideLeaveServerDialog() },
                    onConfirm = {
                        settingsViewModel.leaveServer(serverId, userId)
                    }
                )
            }
        }

        if (settingsState.isDeleteChannelDialogVisible) {
            DeleteChannelDialog(
                channels = settingsState.channels,
                onDismiss = { settingsViewModel.hideDeleteChannelDialog() },
                onConfirm = { channel ->
                    currentUserId?.let { userId ->
                        settingsViewModel.deleteChannel(serverId, channel.channelId, userId)
                    }
                }
            )
        }

        if (settingsState.isAddChannelDialogVisible) {
            AddChannelDialog(
                onDismiss = { settingsViewModel.hideAddChannelDialog() },
                onConfirm = { channelName, channelType ->
                    currentUserId?.let { userId ->
                        settingsViewModel.createChannel(serverId, channelName, channelType, userId)
                    }
                }
            )
        }

        if (settingsState.isRenameChannelDialogVisible) {
            RenameChannelDialog(
                channels = settingsState.channels,
                onDismiss = { settingsViewModel.hideRenameChannelDialog() },
                onConfirm = { channel, newName ->
                    currentUserId?.let { userId ->
                        settingsViewModel.renameChannel(serverId, channel, newName, userId)
                    }
                }
            )
        }

        if (settingsState.isRenameServerDialogVisible && currentServer != null) {
            RenameServerDialog(
                currentServerName = currentServer.name,
                onDismiss = { settingsViewModel.hideRenameServerDialog() },
                onConfirm = { newName ->
                    settingsViewModel.renameServer(serverId, newName)
                }
            )
        }

        if (settingsState.isChangeServerIconDialogVisible && currentServer != null) {
            ChangeServerIconDialog(
                currentIconUrl = currentServer.iconUrl,
                onDismiss = { settingsViewModel.hideChangeServerIconDialog() },
                onConfirm = { iconUrl ->
                    settingsViewModel.changeServerIcon(serverId, iconUrl)
                }
            )
        }

        if (settingsState.isDeleteServerDialogVisible && currentServer != null) {
            DeleteServerDialog(
                serverName = currentServer.name,
                onDismiss = { settingsViewModel.hideDeleteServerDialog() },
                onConfirm = {
                    settingsViewModel.deleteServer(serverId)
                }
            )
        }

        // Show kick member dialog when requested
        if (showKickMemberDialog && currentServer != null) {
            val userId = currentUserId // Store in local variable to enable smart cast
            if (userId != null) {
                KickMemberDialog(
                    isVisible = showKickMemberDialog,
                    members = serverMembers,
                    currentUserId = userId,
                    onDismiss = { showKickMemberDialog = false },
                    onKickMember = { memberId, memberUsername ->
                        settingsViewModel.kickMember(serverId, memberId, userId)
                        showKickMemberDialog = false
                    }
                )
            }
        }

        // Show error snackbar if there's an error
        settingsState.error?.let { errorMessage ->
            LaunchedEffect(errorMessage) {
                // You can show a snackbar here if you have a SnackbarHost
                // For now, we'll just clear the error after showing it
                settingsViewModel.clearError()
            }
        }
    }
}
