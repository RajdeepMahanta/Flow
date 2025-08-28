package com.rajdeep.flow.domain.repository

import com.rajdeep.flow.domain.model.VoiceSession
import kotlinx.coroutines.flow.Flow // Import Flow

/**
 * Repository interface for managing voice channel data and operations.
 */
interface VoiceChannelRepository {

    /**
     * Joins a voice channel.
     *
     * @param serverId The ID of the server.
     * @param channelId The ID of the voice channel.
     * @param userId The ID of the user joining.
     * @return A [Result] holding the [VoiceSession] on success, or an [Exception] on failure.
     */
    suspend fun joinChannel(serverId: String, channelId: String, userId: String): Result<VoiceSession>

    /**
     * Leaves the current voice channel.
     *
     * @return A [Result] indicating success or failure.
     */
    suspend fun leaveChannel(): Result<Unit>

    /**
     * Toggles the mute state for the current user in the voice channel.
     *
     * @param isMuted The desired mute state (true to mute, false to unmute).
     * @return A [Result] indicating success or failure.
     */
    suspend fun toggleMute(isMuted: Boolean): Result<Unit>

    /**
     * Toggles the deafen state for the current user in the voice channel.
     *
     * @param isDeafened The desired deafen state (true to deafen, false to undeafen).
     * @return A [Result] indicating success or failure.
     */
    suspend fun toggleDeafen(isDeafened: Boolean): Result<Unit>

    /**
     * Observes real-time updates for a voice session.
     *
     * @param channelId The ID of the voice channel to observe.
     * @return A [Flow] that emits [VoiceSession] updates.
     */
    fun observeVoiceSessionUpdates(channelId: String): Flow<VoiceSession>

    // TODO: Consider if more granular updates are needed, e.g.,
    // fun observeParticipantUpdates(channelId: String, participantId: String): Flow<VoiceParticipant>
}
