package com.rajdeep.flow.domain.usecase.channel

import com.rajdeep.flow.domain.model.VoiceSession
import com.rajdeep.flow.domain.repository.VoiceChannelRepository // Import the repository interface
import javax.inject.Inject

/**
 * A use case for handling a user joining a voice channel.
 *
 * This class encapsulates the business logic for initiating or joining a voice session.
 */
class JoinVoiceChannelUseCase @Inject constructor(
    private val voiceChannelRepository: VoiceChannelRepository // Inject repository
) {

    /**
     * Executes the business logic for joining a voice channel.
     *
     * @param serverId The ID of the server containing the voice channel.
     * @param channelId The ID of the voice channel to join.
     * @param userId The ID of the user joining the call.
     * @return A [Result] containing the [VoiceSession] on success, or an [Exception] on failure.
     */
    suspend operator fun invoke(serverId: String, channelId: String, userId: String): Result<VoiceSession> {
        // Basic validation can remain in the use case
        if (serverId.isBlank() || channelId.isBlank() || userId.isBlank()) {
            return Result.failure(IllegalArgumentException("Server ID, Channel ID, and User ID must not be blank."))
        }
        // Delegate the actual joining logic to the repository
        return voiceChannelRepository.joinChannel(serverId, channelId, userId)
    }
}
