package com.rajdeep.flow.domain.repository

import com.rajdeep.flow.domain.model.VideoSessionResult
import kotlinx.coroutines.flow.Flow // Import Flow

/**
 * Repository interface for managing video call data and operations.
 */
interface VideoCallRepository {

    /**
     * Joins a video call.
     *
     * @param channelId The ID of the channel for the video call.
     * @param userId The ID of the user joining the call.
     * @return A [Result] holding the [VideoSessionResult] (containing a list of participants) on success,
     *         or an [Exception] on failure.
     */
    suspend fun joinCall(channelId: String, userId: String): Result<VideoSessionResult>

    /**
     * Leaves the current video call.
     *
     * @return A [Result] indicating success or failure.
     */
    suspend fun leaveCall(): Result<Unit>

    /**
     * Toggles the camera state for the current user.
     *
     * @param isCameraOn The desired camera state (true for on, false for off).
     * @return A [Result] indicating success or failure.
     */
    suspend fun toggleCamera(isCameraOn: Boolean): Result<Unit>

    /**
     * Toggles the microphone state for the current user.
     *
     * @param isMicOn The desired microphone state (true for on, false for off).
     * @return A [Result] indicating success or failure.
     */
    suspend fun toggleMic(isMicOn: Boolean): Result<Unit>

    /**
     * Toggles the screen sharing state for the current user.
     *
     * @param isScreenSharing The desired screen sharing state (true to start sharing, false to stop).
     * @return A [Result] indicating success or failure.
     */
    suspend fun toggleScreenShare(isScreenSharing: Boolean): Result<Unit>

    /**
     * Observes real-time updates for a video session.
     *
     * @param channelId The ID of the video channel to observe.
     * @return A [Flow] that emits [VideoSessionResult] updates, primarily participant changes.
     */
    fun observeVideoSessionUpdates(channelId: String): Flow<VideoSessionResult>
}
