package com.rajdeep.flow.domain.usecase.video

import com.rajdeep.flow.domain.repository.VideoCallRepository // Import the repository
import javax.inject.Inject

/**
 * Use case for leaving a video call.
 */
interface LeaveVideoCallUseCase {
    /**
     * Attempts to leave the current video call.
     *
     * @return A [Result] indicating success or failure with an [Exception].
     */
    suspend operator fun invoke(): Result<Unit>
}

/**
 * Fake implementation of [LeaveVideoCallUseCase] for development and testing.
 */
class FakeLeaveVideoCallUseCase @Inject constructor(
    private val videoCallRepository: VideoCallRepository // Inject repository
) : LeaveVideoCallUseCase {
    override suspend fun invoke(): Result<Unit> {
        // Delegate to the repository
        return videoCallRepository.leaveCall()
    }
}
