package com.rajdeep.flow.domain.usecase.voice

import com.rajdeep.flow.domain.repository.VoiceChannelRepository // Import the repository
import javax.inject.Inject

/**
 * Use case for toggling the deafen state in a voice channel.
 */
interface ToggleDeafenUseCase {
    /**
     * Attempts to toggle the user's deafen state.
     *
     * @param targetDeafenState The desired new deafen state (true for deafened, false for undeafened).
     * @return A [Result] indicating success or failure with an [Exception].
     */
    suspend operator fun invoke(targetDeafenState: Boolean): Result<Unit>
}

/**
 * Fake implementation of [ToggleDeafenUseCase] for development and testing.
 */
class FakeToggleDeafenUseCase @Inject constructor(
    private val voiceChannelRepository: VoiceChannelRepository // Inject repository
) : ToggleDeafenUseCase {
    override suspend fun invoke(targetDeafenState: Boolean): Result<Unit> {
        // Delegate to the repository
        return voiceChannelRepository.toggleDeafen(targetDeafenState)
    }
}
