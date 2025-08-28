package com.rajdeep.flow.domain.usecase.video

import com.rajdeep.flow.domain.model.VideoSessionResult
import com.rajdeep.flow.domain.repository.VideoCallRepository // Import the repository
import javax.inject.Inject

/**
 * Use case for joining a video call.
 */
interface JoinVideoCallUseCase {
    /**
     * Attempts to join a video call for the given channel and user.
     *
     * @param channelId The ID of the channel to join.
     * @param userId The ID of the user joining.
     * @return A [Result] indicating success with [VideoSessionResult] or failure with an [Exception].
     */
    suspend operator fun invoke(channelId: String, userId: String): Result<VideoSessionResult>
}

/**
 * Fake implementation of [JoinVideoCallUseCase] for development and testing.
 */
class FakeJoinVideoCallUseCase @Inject constructor(
    private val videoCallRepository: VideoCallRepository // Inject repository
) : JoinVideoCallUseCase {
    override suspend fun invoke(channelId: String, userId: String): Result<VideoSessionResult> {
        // Delegate to the repository
        return videoCallRepository.joinCall(channelId, userId)
    }
}
