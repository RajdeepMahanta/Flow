package com.rajdeep.flow.domain.usecase.voice

import com.rajdeep.flow.domain.repository.VoiceChannelRepository // Import the repository
import javax.inject.Inject

/**
 * Use case for toggling the mute state in a voice channel.
 */
interface ToggleMuteUseCase {
    /**
     * Attempts to toggle the user's mute state.
     *
     * @param targetMuteState The desired new mute state (true for muted, false for unmuted).
     * @return A [Result] indicating success or failure with an [Exception].
     */
    suspend operator fun invoke(targetMuteState: Boolean): Result<Unit>
}

/**
 * Fake implementation of [ToggleMuteUseCase] for development and testing.
 */
class FakeToggleMuteUseCase @Inject constructor(
    private val voiceChannelRepository: VoiceChannelRepository // Inject repository
) : ToggleMuteUseCase {
    override suspend fun invoke(targetMuteState: Boolean): Result<Unit> {
        // Delegate to the repository
        return voiceChannelRepository.toggleMute(targetMuteState)
    }
}
