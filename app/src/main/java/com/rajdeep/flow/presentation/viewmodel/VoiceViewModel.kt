package com.rajdeep.flow.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rajdeep.flow.domain.model.VoiceParticipant
import com.rajdeep.flow.domain.repository.UserRepository
import com.rajdeep.flow.domain.repository.VoiceChannelRepository // Import VoiceChannelRepository
import com.rajdeep.flow.domain.usecase.channel.JoinVoiceChannelUseCase
import com.rajdeep.flow.domain.usecase.voice.LeaveVoiceChannelUseCase
import com.rajdeep.flow.domain.usecase.voice.ToggleDeafenUseCase
import com.rajdeep.flow.domain.usecase.voice.ToggleMuteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VoiceViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val voiceChannelRepository: VoiceChannelRepository, // Inject VoiceChannelRepository
    private val joinVoiceChannelUseCase: JoinVoiceChannelUseCase,
    private val leaveVoiceChannelUseCase: LeaveVoiceChannelUseCase,
    private val toggleMuteUseCase: ToggleMuteUseCase,
    private val toggleDeafenUseCase: ToggleDeafenUseCase
) : ViewModel() {

    private val _voiceState = MutableStateFlow<VoiceScreenState>(VoiceScreenState.Disconnected)
    val voiceState = _voiceState.asStateFlow()
    private val TAG = "VoiceViewModel"
    private var sessionObserverJob: Job? = null
    private var currentActiveChannelId: String? = null

    fun onJoinChannel(serverId: String, channelId: String) {
        if (_voiceState.value == VoiceScreenState.Loading || (_voiceState.value is VoiceScreenState.Connected && currentActiveChannelId == channelId)) {
            Log.d(TAG, "onJoinChannel: Already loading or connected to the same channel. Ignoring call.")
            return
        }
        // Immediately cancel any previous observer before attempting to join a new channel or re-join.
        sessionObserverJob?.cancel()
        currentActiveChannelId = channelId // Store the active channel ID

        val currentUserId = userRepository.getCurrentUserId()
        if (currentUserId == null) {
            Log.e(TAG, "onJoinChannel: User not logged in. Cannot join voice channel.")
            _voiceState.value = VoiceScreenState.Error("User not authenticated. Cannot join channel.")
            return
        }

        Log.d(TAG, "onJoinChannel: Attempting to join channel $channelId on server $serverId for user $currentUserId")
        viewModelScope.launch {
            _voiceState.value = VoiceScreenState.Loading
            val result = joinVoiceChannelUseCase(serverId, channelId, currentUserId)
            result.fold(
                onSuccess = { voiceSession ->
                    Log.d(TAG, "onJoinChannel: Successfully joined channel. Participants: ${voiceSession.participants.size}")
                    val localUser = voiceSession.participants.firstOrNull { it.id == currentUserId }
                    _voiceState.value = VoiceScreenState.Connected(
                        participants = voiceSession.participants,
                        isMuted = localUser?.isMuted ?: false,
                        isDeafened = localUser?.isDeafened ?: false
                    )
                    observeSessionUpdates(channelId, currentUserId)
                },
                onFailure = { exception ->
                    Log.e(TAG, "onJoinChannel: Failed to join channel", exception)
                    _voiceState.value = VoiceScreenState.Error(exception.message ?: "Unknown error joining voice channel")
                    currentActiveChannelId = null // Reset on failure
                }
            )
        }
    }

    private fun observeSessionUpdates(channelId: String, localUserId: String) {
        sessionObserverJob?.cancel() // Ensure previous job is cancelled before starting a new one
        sessionObserverJob = viewModelScope.launch {
            Log.d(TAG, "observeSessionUpdates: Starting to observe session for channel $channelId")
            try {
                voiceChannelRepository.observeVoiceSessionUpdates(channelId).collectLatest { session ->
                    Log.d(TAG, "observeSessionUpdates: Received session update with ${session.participants.size} participants.")
                    val localUser = session.participants.firstOrNull { it.id == localUserId }
                    _voiceState.update { currentState ->
                        if (currentState is VoiceScreenState.Connected && currentActiveChannelId == channelId) {
                            currentState.copy(
                                participants = session.participants,
                                isMuted = localUser?.isMuted ?: currentState.isMuted,
                                isDeafened = localUser?.isDeafened ?: currentState.isDeafened
                            )
                        } else {
                            // If not connected or channelId changed, do not update.
                            // This might happen if user disconnects while an update is pending.
                            currentState 
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "observeSessionUpdates: Error collecting session updates for $channelId", e)
                // Optionally, transition to an error state or attempt to re-observe.
                // For now, just log. If the flow is cancelled, this catch might not be strictly necessary
                // unless the flow itself can throw errors.
            } finally {
                Log.d(TAG, "observeSessionUpdates: Observation for $channelId ended.")
            }
        }
    }

    fun onLeaveChannel() {
        Log.d(TAG, "onLeaveChannel: Attempting to leave channel.")
        sessionObserverJob?.cancel()
        sessionObserverJob = null
        currentActiveChannelId = null
        
        viewModelScope.launch {
            val result = leaveVoiceChannelUseCase()
            result.fold(
                onSuccess = {
                    Log.d(TAG, "onLeaveChannel: Successfully left channel.")
                    _voiceState.value = VoiceScreenState.Disconnected
                },
                onFailure = { exception ->
                    Log.e(TAG, "onLeaveChannel: Failed to leave channel", exception)
                    // Even if leaving failed in repo, UI should reflect disconnection.
                    _voiceState.value = VoiceScreenState.Disconnected 
                }
            )
        }
    }

    fun onMuteToggle() {
        val currentState = _voiceState.value
        if (currentState is VoiceScreenState.Connected) {
            val newMuteState = !currentState.isMuted
            Log.d(TAG, "onMuteToggle: Attempting to set mute state to $newMuteState")
            viewModelScope.launch {
                toggleMuteUseCase(newMuteState).onFailure { exception ->
                     Log.e(TAG, "onMuteToggle: Failed to set mute state in repo", exception)
                     // UI will be updated by the flow. If repo call fails, flow won't show the change.
                     // Optionally, show a temporary error message to the user.
                }
            }
        }
    }

    fun onDeafenToggle() {
        val currentState = _voiceState.value
        if (currentState is VoiceScreenState.Connected) {
            val newDeafenState = !currentState.isDeafened
            Log.d(TAG, "onDeafenToggle: Attempting to set deafen state to $newDeafenState")
            viewModelScope.launch {
                toggleDeafenUseCase(newDeafenState).onFailure { exception ->
                    Log.e(TAG, "onDeafenToggle: Failed to set deafen state in repo", exception)
                    // UI will be updated by the flow.
                }
            }
        }
    }

    // Helper is not strictly needed anymore if state updates are fully driven by flow,
    // but can be kept if direct optimistic updates were desired (which we removed from toggles).
    // private fun VoiceScreenState.copyIfConnected(participants: List<VoiceParticipant>? = null, isMuted: Boolean? = null, isDeafened: Boolean? = null): VoiceScreenState {
    //     return if (this is VoiceScreenState.Connected) {
    //         this.copy(
    //             participants = participants ?: this.participants,
    //             isMuted = isMuted ?: this.isMuted,
    //             isDeafened = isDeafened ?: this.isDeafened
    //         )
    //     } else {
    //         this
    //     }
    // }

    override fun onCleared() {
        super.onCleared()
        Log.d(TAG, "onCleared: Cancelling session observer job.")
        sessionObserverJob?.cancel()
        sessionObserverJob = null
    }
}

sealed interface VoiceScreenState {
    object Loading : VoiceScreenState
    object Disconnected : VoiceScreenState
    object Connecting : VoiceScreenState // May be redundant if Loading covers pre-join phase
    data class Connected(
        val participants: List<VoiceParticipant>,
        val isMuted: Boolean = false,
        val isDeafened: Boolean = false
    ) : VoiceScreenState
    data class Error(val message: String) : VoiceScreenState
}
