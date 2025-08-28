package com.rajdeep.flow.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rajdeep.flow.domain.model.Channel
import com.rajdeep.flow.domain.usecase.channel.CreateChannelUseCase
import com.rajdeep.flow.domain.usecase.channel.DeleteChannelUseCase
import com.rajdeep.flow.domain.usecase.channel.GetChannelsUseCase
import com.rajdeep.flow.domain.usecase.channel.RenameChannelUseCase
import com.rajdeep.flow.domain.usecase.server.RenameServerUseCase
import com.rajdeep.flow.domain.usecase.server.ChangeServerIconUseCase
import com.rajdeep.flow.domain.usecase.server.DeleteServerUseCase
import com.rajdeep.flow.domain.usecase.server.KickMemberUseCase
import com.rajdeep.flow.domain.usecase.server.LeaveServerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ServerSettingsUiState(
    val channels: List<Channel> = emptyList(),
    val isDeleteChannelDialogVisible: Boolean = false,
    val isAddChannelDialogVisible: Boolean = false,
    val isRenameChannelDialogVisible: Boolean = false,
    val isRenameServerDialogVisible: Boolean = false,
    val isChangeServerIconDialogVisible: Boolean = false,
    val isDeleteServerDialogVisible: Boolean = false,
    val isLeaveServerDialogVisible: Boolean = false,
    val isLoading: Boolean = false,
    val isCreatingChannel: Boolean = false,
    val isRenamingChannel: Boolean = false,
    val isRenamingServer: Boolean = false,
    val isChangingServerIcon: Boolean = false,
    val isDeletingServer: Boolean = false,
    val isLeavingServer: Boolean = false,
    val error: String? = null
)

sealed class ServerSettingsEvent {
    object ServerDeleted : ServerSettingsEvent()
    object ServerLeft : ServerSettingsEvent()
}

@HiltViewModel
class ServerSettingsViewModel @Inject constructor(
    private val getChannelsUseCase: GetChannelsUseCase,
    private val deleteChannelUseCase: DeleteChannelUseCase,
    private val createChannelUseCase: CreateChannelUseCase,
    private val renameChannelUseCase: RenameChannelUseCase,
    private val renameServerUseCase: RenameServerUseCase,
    private val changeServerIconUseCase: ChangeServerIconUseCase,
    private val deleteServerUseCase: DeleteServerUseCase,
    private val leaveServerUseCase: LeaveServerUseCase,
    private val kickMemberUseCase: KickMemberUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ServerSettingsUiState())
    val uiState: StateFlow<ServerSettingsUiState> = _uiState.asStateFlow()

    private val _oneTimeEvent = MutableStateFlow<ServerSettingsEvent?>(null)
    val oneTimeEvent: StateFlow<ServerSettingsEvent?> = _oneTimeEvent.asStateFlow()

    fun loadChannels(serverId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getChannelsUseCase(serverId).collect { channels ->
                _uiState.update {
                    it.copy(
                        channels = channels,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun showDeleteChannelDialog() {
        _uiState.update { it.copy(isDeleteChannelDialogVisible = true) }
    }

    fun hideDeleteChannelDialog() {
        _uiState.update { it.copy(isDeleteChannelDialogVisible = false) }
    }

    fun showAddChannelDialog() {
        _uiState.update { it.copy(isAddChannelDialogVisible = true) }
    }

    fun hideAddChannelDialog() {
        _uiState.update { it.copy(isAddChannelDialogVisible = false) }
    }

    fun showRenameChannelDialog() {
        _uiState.update { it.copy(isRenameChannelDialogVisible = true) }
    }

    fun hideRenameChannelDialog() {
        _uiState.update { it.copy(isRenameChannelDialogVisible = false) }
    }

    fun showRenameServerDialog() {
        _uiState.update { it.copy(isRenameServerDialogVisible = true) }
    }

    fun hideRenameServerDialog() {
        _uiState.update { it.copy(isRenameServerDialogVisible = false) }
    }

    fun showChangeServerIconDialog() {
        _uiState.update { it.copy(isChangeServerIconDialogVisible = true) }
    }

    fun hideChangeServerIconDialog() {
        _uiState.update { it.copy(isChangeServerIconDialogVisible = false) }
    }

    fun showDeleteServerDialog() {
        _uiState.update { it.copy(isDeleteServerDialogVisible = true) }
    }

    fun hideDeleteServerDialog() {
        _uiState.update { it.copy(isDeleteServerDialogVisible = false) }
    }

    fun showLeaveServerDialog() {
        _uiState.update { it.copy(isLeaveServerDialogVisible = true) }
    }

    fun hideLeaveServerDialog() {
        _uiState.update { it.copy(isLeaveServerDialogVisible = false) }
    }

    fun createChannel(serverId: String, channelName: String, channelType: String, userId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCreatingChannel = true) }

            val newChannel = createChannelUseCase(serverId, channelName, channelType, userId)

            if (newChannel != null) {
                hideAddChannelDialog()
                // Refresh channels to show the new one
                getChannelsUseCase.refresh(serverId)
            } else {
                _uiState.update {
                    it.copy(
                        error = "Failed to create channel. Please try again.",
                        isCreatingChannel = false
                    )
                }
            }

            _uiState.update { it.copy(isCreatingChannel = false) }
        }
    }

    fun renameChannel(serverId: String, channel: Channel, newChannelName: String, userId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRenamingChannel = true) }

            val updatedChannel = renameChannelUseCase(serverId, channel.channelId, newChannelName, userId)

            if (updatedChannel != null) {
                hideRenameChannelDialog()
                // Refresh channels to show the updated name
                getChannelsUseCase.refresh(serverId)
            } else {
                _uiState.update {
                    it.copy(
                        error = "Failed to rename channel. Please try again.",
                        isRenamingChannel = false
                    )
                }
            }

            _uiState.update { it.copy(isRenamingChannel = false) }
        }
    }

    fun renameServer(serverId: String, newServerName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRenamingServer = true) }

            val updatedServer = renameServerUseCase(serverId, newServerName)

            if (updatedServer != null) {
                hideRenameServerDialog()
                // The server name will be updated in the main server list automatically
                // through the existing server data flow
            } else {
                _uiState.update {
                    it.copy(
                        error = "Failed to rename server. Please try again.",
                        isRenamingServer = false
                    )
                }
            }

            _uiState.update { it.copy(isRenamingServer = false) }
        }
    }

    fun changeServerIcon(serverId: String, newIconUrl: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isChangingServerIcon = true) }

            val updatedServer = changeServerIconUseCase(serverId, newIconUrl)

            if (updatedServer != null) {
                hideChangeServerIconDialog()
                // The server icon will be updated in the main server list automatically
                // through the existing server data flow
            } else {
                _uiState.update {
                    it.copy(
                        error = "Failed to change server icon. Please try again.",
                        isChangingServerIcon = false
                    )
                }
            }

            _uiState.update { it.copy(isChangingServerIcon = false) }
        }
    }

    fun deleteChannel(serverId: String, channelId: String, userId: String) {
        viewModelScope.launch {
            val success = deleteChannelUseCase(serverId, channelId, userId)
            if (success) {
                hideDeleteChannelDialog()
            } else {
                _uiState.update { it.copy(error = "Failed to delete channel") }
            }
        }
    }

    fun deleteServer(serverId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDeletingServer = true) }

            val success = deleteServerUseCase(serverId)

            if (success) {
                hideDeleteServerDialog()
                _oneTimeEvent.value = ServerSettingsEvent.ServerDeleted
                // Server deletion successful - the UI will handle navigation
                // since the server will be removed from the server list automatically
            } else {
                _uiState.update {
                    it.copy(
                        error = "Failed to delete server. Please try again.",
                        isDeletingServer = false
                    )
                }
            }

            _uiState.update { it.copy(isDeletingServer = false) }
        }
    }

    fun leaveServer(serverId: String, userId: String) {
        viewModelScope.launch {
            android.util.Log.d("ServerSettingsViewModel", "Starting leave server process for serverId: $serverId, userId: $userId")
            _uiState.update { it.copy(isLeavingServer = true) }

            val success = leaveServerUseCase(serverId, userId)

            if (success) {
                android.util.Log.d("ServerSettingsViewModel", "Server leave successful - emitting ServerLeft event")
                // Don't hide dialog here - let the UI handle it
                _oneTimeEvent.value = ServerSettingsEvent.ServerLeft
                android.util.Log.d("ServerSettingsViewModel", "ServerLeft event emitted successfully")
                // Server leave successful - the UI will handle navigation
                // since the server will be removed from the user's server list automatically
                _uiState.update { it.copy(isLeavingServer = false) }
            } else {
                android.util.Log.e("ServerSettingsViewModel", "Server leave failed")
                _uiState.update {
                    it.copy(
                        error = "Failed to leave server. Please try again.",
                        isLeavingServer = false
                    )
                }
            }
        }
    }

    /**
     * Kicks a member from the server. Only the server owner can perform this action.
     *
     * @param serverId The ID of the server
     * @param memberUserId The ID of the member to kick
     * @param ownerUserId The ID of the current user (must be the server owner)
     */
    fun kickMember(serverId: String, memberUserId: String, ownerUserId: String) {
        viewModelScope.launch {
            val success = kickMemberUseCase(serverId, memberUserId, ownerUserId)

            if (success) {
                // Member kicked successfully - the member list will update automatically
                // through the existing data flow in ServerMembersScreen
            } else {
                _uiState.update {
                    it.copy(error = "Failed to kick member. You may not have permission to perform this action.")
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun consumeOneTimeEvent() {
        _oneTimeEvent.value = null
    }
}
