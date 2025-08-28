package com.rajdeep.flow.domain.usecase.voice

import com.rajdeep.flow.domain.repository.VoiceChannelRepository // Import the repository
import javax.inject.Inject

/**
 * Use case for leaving a voice channel.
 */
interface LeaveVoiceChannelUseCase {
    /**
     * Attempts to leave the current voice channel.
     *
     * @return A [Result] indicating success or failure with an [Exception].
     */
    suspend operator fun invoke(): Result<Unit>
}

/**
 * Fake implementation of [LeaveVoiceChannelUseCase] for development and testing.
 */
class FakeLeaveVoiceChannelUseCase @Inject constructor(
    private val voiceChannelRepository: VoiceChannelRepository // Inject repository
) : LeaveVoiceChannelUseCase {
    override suspend fun invoke(): Result<Unit> {
        // Delegate to the repository
        return voiceChannelRepository.leaveChannel()
    }
}
