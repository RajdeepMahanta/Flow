package com.rajdeep.flow.domain.usecase.video

import com.rajdeep.flow.domain.repository.VideoCallRepository // Import the repository
import javax.inject.Inject

/**
 * Use case for toggling the local user's camera.
 */
interface ToggleCameraUseCase {
    /**
     * Attempts to toggle the camera state.
     *
     * @param isCameraOn The desired new state of the camera (true for on, false for off).
     * @return A [Result] indicating success or failure with an [Exception].
     */
    suspend operator fun invoke(isCameraOn: Boolean): Result<Unit>
}

/**
 * Fake implementation of [ToggleCameraUseCase] for development and testing.
 */
class FakeToggleCameraUseCase @Inject constructor(
    private val videoCallRepository: VideoCallRepository // Inject repository
) : ToggleCameraUseCase {
    override suspend fun invoke(isCameraOn: Boolean): Result<Unit> {
        // Delegate to the repository
        return videoCallRepository.toggleCamera(isCameraOn)
    }
}
