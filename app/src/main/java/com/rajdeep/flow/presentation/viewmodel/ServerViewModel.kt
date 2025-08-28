package com.rajdeep.flow.presentation.viewmodel

import android.net.Uri
import android.util.Log // Ensure Log is imported
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.rajdeep.flow.data.remote.firebase.storage.UploadResult
import com.rajdeep.flow.domain.model.Server
import com.rajdeep.flow.domain.usecase.auth.GetCurrentUserUseCase
import com.rajdeep.flow.domain.usecase.media.UploadFileUseCase
import com.rajdeep.flow.domain.usecase.server.CreateServerUseCase
import com.rajdeep.flow.domain.usecase.server.GetUserServersUseCase
import com.rajdeep.flow.domain.usecase.server.JoinServerUseCase
import com.rajdeep.flow.domain.repository.ServerRepository
import com.rajdeep.flow.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ServerViewModel @Inject constructor(
    private val getUserServersUseCase: GetUserServersUseCase,
    private val createServerUseCase: CreateServerUseCase,
    private val joinServerUseCase: JoinServerUseCase,
    val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val uploadFileUseCase: UploadFileUseCase,
    private val serverRepository: ServerRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _serverState = MutableStateFlow<ServerScreenState>(ServerScreenState.Idle)
    val serverState: StateFlow<ServerScreenState> = _serverState.asStateFlow()

    private val _selectedServer = MutableStateFlow<Server?>(null)
    val selectedServer: StateFlow<Server?> = _selectedServer.asStateFlow()

    private val _oneTimeEvent = MutableStateFlow<OneTimeServerEvent?>(null)
    val oneTimeEvent: StateFlow<OneTimeServerEvent?> = _oneTimeEvent.asStateFlow()

    private val _currentUser = MutableStateFlow<FirebaseUser?>(null)

    init {
        observeCurrentUserAndLoadServers()
    }

    private fun observeCurrentUserAndLoadServers() {
        viewModelScope.launch {
            getCurrentUserUseCase().collect { user ->
                _currentUser.value = user
                if (user != null) {
                    loadServersInternal(user.uid)
                } else {
                    _serverState.value = ServerScreenState.Error("User not authenticated.")
                    _selectedServer.value = null
                    if (_serverState.value is ServerScreenState.Success) {
                        _serverState.value = ServerScreenState.Success(emptyList())
                    }
                }
            }
        }
    }

    private fun loadServersInternal(userId: String) {
        viewModelScope.launch {
            getUserServersUseCase(userId)
                .onStart { _serverState.value = ServerScreenState.Loading }
                .catch { e ->
                    _serverState.value =
                        ServerScreenState.Error("Failed to load servers: ${e.localizedMessage}")
                }
                .collect { servers ->
                    _serverState.value = ServerScreenState.Success(servers)
                    val currentSelected = _selectedServer.value
                    if (currentSelected == null && servers.isNotEmpty()) {
                        _selectedServer.value = servers.firstOrNull()
                    } else if (servers.isEmpty()) {
                        _selectedServer.value = null
                    } else if (currentSelected != null && !servers.any { it.serverId == currentSelected.serverId }) {
                        _selectedServer.value = servers.firstOrNull()
                    }
                    _selectedServer.value?.let { selected ->
                        servers.find { it.serverId == selected.serverId }?.let {
                            if (it !== selected) _selectedServer.value = it
                        }
                    }
                }
        }
    }

    fun createServer(serverName: String, iconImageUri: Uri?) {
        viewModelScope.launch {
            val user = _currentUser.value
            if (user == null) {
                Log.w("ServerViewModel", "User not authenticated at the time of createServer call.")
                _oneTimeEvent.value =
                    OneTimeServerEvent.CreationError("User not authenticated to create server.")
                return@launch
            }
            Log.d("ServerViewModel", "createServer called. User: ${user.uid}, Name: $serverName, IconUri: $iconImageUri")

            if (iconImageUri != null) {
                Log.d("ServerViewModel", "Attempting to upload icon. URI: $iconImageUri")
                val iconFileName = "icon.png" // Using a consistent name
                val path = "server_icons/${user.uid}/${UUID.randomUUID().toString()}/$iconFileName" // Corrected UUID to String
                Log.d("ServerViewModel", "Upload path: $path")

                try { // Added try-catch around the collect block
                    uploadFileUseCase(iconImageUri, path).collect { uploadResult ->
                        Log.d("ServerViewModel", "UploadResult received: $uploadResult")
                        when (uploadResult) {
                            is UploadResult.Success -> {
                                Log.i("ServerViewModel", "Icon upload success. Download URL: ${uploadResult.downloadUrl}")
                                val result = createServerUseCase(serverName, user.uid, uploadResult.downloadUrl)
                                result.fold(
                                    onSuccess = { (newServerId, newServerNameResult) -> // Renamed to avoid conflict
                                        Log.i("ServerViewModel", "Server creation success with icon: $newServerId, $newServerNameResult")
                                        _oneTimeEvent.value = OneTimeServerEvent.CreationSuccess(
                                            newServerId,
                                            newServerNameResult
                                        )
                                    },
                                    onFailure = { e ->
                                        Log.e("ServerViewModel", "Server creation with icon failed AFTER successful icon upload. Error: ${e.message}", e)
                                        _oneTimeEvent.value = OneTimeServerEvent.CreationError(
                                            e.localizedMessage ?: "Failed to create server after icon upload."
                                        )
                                    }
                                )
                            }
                            is UploadResult.Failure -> {
                                Log.e("ServerViewModel", "Icon upload failed. Message: ${uploadResult.exception.message}")
                                _oneTimeEvent.value = OneTimeServerEvent.CreationError(
                                    uploadResult.exception.message ?: "Failed to upload server icon."
                                )
                            }
                            is UploadResult.Loading -> {
                                Log.d("ServerViewModel", "Icon uploading...")
                            }
                            is UploadResult.Progress -> {
                                Log.d("ServerViewModel", "Icon upload progress: ${uploadResult.percentage}%")
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("ServerViewModel", "Exception during uploadFileUseCase.collect or subsequent logic: ${e.message}", e)
                    _oneTimeEvent.value = OneTimeServerEvent.CreationError("An unexpected error occurred during icon processing: ${e.localizedMessage}")
                }
            } else {
                // No icon provided, create server with null iconUrl
                Log.d("ServerViewModel", "Creating server without icon. User: ${user.uid}, Name: $serverName")
                val result = createServerUseCase(serverName, user.uid, null)
                result.fold(
                    onSuccess = { (newServerId, newServerNameResult) -> // Renamed to avoid conflict
                        Log.i("ServerViewModel", "Server creation success without icon: $newServerId, $newServerNameResult")
                        _oneTimeEvent.value =
                            OneTimeServerEvent.CreationSuccess(newServerId, newServerNameResult)
                    },
                    onFailure = { e ->
                        Log.e("ServerViewModel", "Server creation failed (no icon). Error: ${e.message}", e)
                        _oneTimeEvent.value = OneTimeServerEvent.CreationError(
                            e.localizedMessage ?: "Failed to create server."
                        )
                    }
                )
            }
        }
    }

    fun joinServer(serverName: String) {
        viewModelScope.launch {
            val user = _currentUser.value
            if (user == null) {
                Log.w("ServerViewModel", "User not authenticated at the time of joinServer call.")
                _oneTimeEvent.value =
                    OneTimeServerEvent.JoinError("User not authenticated to join server.")
                return@launch
            }

            Log.d("ServerViewModel", "joinServer called. User: ${user.uid}, ServerName: $serverName")

            val result = joinServerUseCase(serverName, user.uid)
            result.fold(
                onSuccess = { server ->
                    Log.i("ServerViewModel", "Server join success: ${server.serverId}, ${server.name}")
                    _oneTimeEvent.value = OneTimeServerEvent.JoinSuccess(server.serverId, server.name)
                },
                onFailure = { e ->
                    Log.e("ServerViewModel", "Server join failed. Error: ${e.message}", e)
                    _oneTimeEvent.value = OneTimeServerEvent.JoinError(
                        e.localizedMessage ?: "Failed to join server."
                    )
                }
            )
        }
    }

    fun onServerSelected(server: Server?) {
        _selectedServer.value = server
    }

    /**
     * Refreshes the server list for the current user
     */
    fun refreshServers() {
        val user = _currentUser.value
        if (user != null) {
            loadServersInternal(user.uid)
        }
    }

    /**
     * Gets the members of a specific server
     * Returns a Flow of List<Map<String, Any>> containing member data
     */
    fun getServerMembers(serverId: String) = serverRepository.getServerMembers(serverId)

    /**
     * Gets enriched server members with complete user details for kick member dialog
     * Returns a Flow of List<Map<String, Any>> containing member data with user details
     */
    fun getEnrichedServerMembers(serverId: String) = kotlinx.coroutines.flow.flow {
        serverRepository.getServerMembers(serverId).collect { memberDataList ->
            val enrichedMembers = mutableListOf<Map<String, Any>>()

            for (memberData in memberDataList) {
                val userId = memberData["user_id"] as? String
                if (userId != null) {
                    try {
                        // Fetch user details from repository
                        val user = userRepository.fetchAndCacheRemoteUser(userId)
                        if (user != null) {
                            // Create enriched member data with user details
                            val enrichedMember = memberData.toMutableMap().apply {
                                put("username", user.username)
                                put("avatar_url", user.avatarUrl ?: "")
                                put("status", user.status)
                                put("email", user.email)
                            }
                            enrichedMembers.add(enrichedMember)
                        } else {
                            // Fallback to basic member data if user details can't be fetched
                            val fallbackMember = memberData.toMutableMap().apply {
                                put("username", "Unknown User")
                                put("avatar_url", "")
                                put("status", "Offline")
                                put("email", "")
                            }
                            enrichedMembers.add(fallbackMember)
                        }
                    } catch (e: Exception) {
                        Log.e("ServerViewModel", "Error fetching user details for $userId: ${e.message}")
                        // Fallback to basic member data
                        val fallbackMember = memberData.toMutableMap().apply {
                            put("username", "Unknown User")
                            put("avatar_url", "")
                            put("status", "Offline")
                            put("email", "")
                        }
                        enrichedMembers.add(fallbackMember)
                    }
                }
            }
            emit(enrichedMembers)
        }
    }

    fun consumeOneTimeEvent() {
        _oneTimeEvent.value = null
    }
}

sealed interface ServerScreenState {
    object Idle : ServerScreenState
    object Loading : ServerScreenState
    data class Success(val servers: List<Server>) : ServerScreenState
    data class Error(val message: String) : ServerScreenState
}

sealed interface OneTimeServerEvent {
    data class CreationSuccess(val newServerId: String, val newServerName: String) : OneTimeServerEvent
    data class CreationError(val message: String) : OneTimeServerEvent
    data class JoinSuccess(val serverId: String, val serverName: String) : OneTimeServerEvent
    data class JoinError(val message: String) : OneTimeServerEvent
}
