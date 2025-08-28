package com.rajdeep.flow.domain.usecase.video

import com.rajdeep.flow.domain.repository.VideoCallRepository // Import the repository
import javax.inject.Inject

/**
 * Use case for toggling screen sharing.
 */
interface ToggleScreenShareUseCase {
    /**
     * Attempts to toggle the screen sharing state.
     *
     * @param isScreenSharing The desired new state of screen sharing (true to start, false to stop).
     * @return A [Result] indicating success or failure with an [Exception].
     */
    suspend operator fun invoke(isScreenSharing: Boolean): Result<Unit>
}

/**
 * Fake implementation of [ToggleScreenShareUseCase] for development and testing.
 */
class FakeToggleScreenShareUseCase @Inject constructor(
    private val videoCallRepository: VideoCallRepository // Inject repository
) : ToggleScreenShareUseCase {
    override suspend fun invoke(isScreenSharing: Boolean): Result<Unit> {
        // Delegate to the repository
        return videoCallRepository.toggleScreenShare(isScreenSharing)
    }
}
